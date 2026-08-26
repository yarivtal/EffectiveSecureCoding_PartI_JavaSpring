import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.TimeoutException;

class CheckoutDemo {
    private final Database m_database;
    private final ItemRepository m_itemRepository;
    private final OrdersRepository m_orders;
    private final InventoryRepository m_inventory;
    private final CheckoutAttemptsRepository m_checkoutAttempts;
    private final AuditLog m_auditLog;
    private final Clock m_clock;
    private final CheckoutAuthorization m_authorization;
    private final CheckoutStagingFactory m_stagingFactory;
    private final CCProcessorGateway m_ccprocessor;

    public CheckoutDemo(
        Database database,
        ItemRepository itemRepository,
        OrdersRepository orders,
        InventoryRepository inventory,
        CheckoutAttemptsRepository checkoutAttempts,
        AuditLog auditLog,
        Clock clock,
        CheckoutAuthorization authorization,
        CheckoutStagingFactory stagingFactory,
        CCProcessorGateway ccprocessor
    ) {
        m_database = database;
        m_itemRepository = itemRepository;
        m_orders = orders;
        m_inventory = inventory;
        m_checkoutAttempts = checkoutAttempts;
        m_auditLog = auditLog;
        m_clock = clock;
        m_authorization = authorization;
        m_stagingFactory = stagingFactory;
        m_ccprocessor = ccprocessor;
    }

    private ReturnUrl buildAfterPaymentUrl(CheckoutAttemptId attemptId) {
        return new ReturnUrl(
            "https://example.com/checkout/attempts/" + attemptId + "/return"
        );
    }

    private static final Duration EXPIRATION = Duration.ofMinutes(15);

    public CheckoutStartResponse startCheckout(
            AuthenticatedUser actor,
            ItemId itemId
    ) {
        // Steps 1-2: Validate checkout request and authorize actor.
        Item item = m_itemRepository.reserve(itemId, EXPIRATION);
        if (!item.isAvailable()) {
            throw new SoldOutException(itemId);
        }

        m_authorization.requireCanBuy(actor, item);

        // call prepareCheckoutSessionStart to do the work (steps 3-9)
        CheckoutSessionStart start = prepareCheckoutSessionStart(
            actor, item, m_clock.instant()
        );

        // Continue to steps 10-12, or return an existing state
        return switch (start) {
            case ProviderSessionCreationRequired required ->
                createProviderPaymentSession(required);

            case ExistingStartedSession started ->
                CheckoutStartResponse.ccprocessorSessionStarted(
                    started.attemptId(),
                    started.sessionId(),
                    started.sessionData()
                );

            case FinalizedCheckoutAttempt finalized ->
                CheckoutStartResponse.finalized(
                    finalized.attemptId(), finalized.finalStatus()
                );
        };
    }

    private CheckoutSessionStart prepareCheckoutSessionStart(
            AuthenticatedUser actor,
            Item item,
            Instant now
    ) {
        // Step 3: Atomically create or resume the current attempt.
        try (CheckoutAttemptTransaction attempt =
                createOrResumeCheckoutAttempt(actor, item)
        ) {
            if (!attempt.hasExistingAttempt()) {
                // New open attempt ==>
                //    Step 4: Create a server-side checkout attempt ID.
                CheckoutAttemptId newId = CheckoutAttemptId.newRandom();
                //    ... and then continue to steps 5-8
                Instant expiresAt = now.plus(EXPIRATION);
                CheckoutSessionStart start = createCheckoutStagingArea(
                    newId, attempt, actor, item, expiresAt
                );

                // Step 9: Commit only local staged state.
                // No provider call happens inside commit().
                attempt.commit();
                return start;
            }

            // From this point code is read-only path - we only need
            // to understand what the existing state is and return it.
            // Commit can be omitted since commit/rollback are a no-op.

    	CheckoutAttemptId attemptId = attempt.id().get();

            if (attempt.isFinalized()) {
                return new FinalizedCheckoutAttempt(
                    attemptId,
                    attempt.finalStatus()
                );
            }

            Optional<CCProcessorSessionId> sessionId =
                attempt.ccprocessorSessionId();

            if (sessionId.isPresent()) {
                return new ExistingStartedSession(
                    attemptId,
                    sessionId.get(),
                    attempt.ccprocessorSessionData()
                );
            }

            return new ProviderSessionCreationRequired(
                attemptId,
                attempt.merchantReference(),
                attempt.price(),
                attempt.sessionIdempotencyKey()
            );
        }
    }

    private CheckoutSessionStart createCheckoutStagingArea(
            CheckoutAttemptId attemptId,
            CheckoutAttemptTransaction attempt,
            AuthenticatedUser actor,
            Item item,
            Instant expiresAt
    ) {
        // Step 5: Create the merchant reference sent to CCProcessor.
        CCProcessorMerchantReference merchantReference =
            CCProcessorMerchantReference.from(attemptId);

        // Step 6: Create the idempotency key for this
        //         POST /paysession call.
        CCProcessorIdempotencyKey sessionIdempotencyKey =
            CCProcessorIdempotencyKey.forCreateSession(attemptId);

        // The next call generates a checkout staging area. It's also
        // Step 7: Record the provider-facing identifiers before the
        // network call. If POST /paysession times out, these values
        // are what let us retry safely.
        attempt.initWithOpenAttempt(
            attemptId,
            actor,
            item,
            merchantReference,
            sessionIdempotencyKey,
            expiresAt
        );
        CheckoutStaging staging = attempt.getStagingArea();

        // Step 8: Stage local work in durable staging/hold records.
        staging.createPaymentPendingOrder();
        staging.reserveInventoryUntilExpiration();
        staging.recordAuditEvent(m_auditLog);

        return new ProviderSessionCreationRequired(
            attemptId,
            merchantReference,
            item.price(),
            sessionIdempotencyKey
        );
    }

    private CheckoutStartResponse createProviderPaymentSession(
            ProviderSessionCreationRequired required
    ) {
        try {
            // Step 10: Create or resume the provider session using the
            // same operation-specific idempotency key.
            CCProcessorSession session = m_ccprocessor.createSession(
                required.merchantReference(),
                required.price(),
                buildAfterPaymentUrl(required.attemptId()),
                required.sessionIdempotencyKey()
            );

            // Step 11: Store the provider session before returning it.
            // Session is idempotent for the stored idempotency key.
            recordProviderSession(required.attemptId(), session);

            return CheckoutStartResponse.ccprocessorSessionStarted(
                required.attemptId(),
                session.id(),
                session.sessionData()
            );
        } catch (TimeoutException ex) {
            // Step 12: Timeout means unknown outcome, not failure.
            markSessionCreationUnknown(required.attemptId());
            return CheckoutStartResponse.retryLater(required);
        }
    }

    private void recordProviderSession(
            CheckoutAttemptId attemptId,
            CCProcessorSession session
    ) {
        try (CheckoutAttemptTransaction attempt = m_checkoutAttempts.loadForUpdate(attemptId)) {
            attempt.recordCCProcessorSession(session);
            attempt.commit();
        }

    }

    private void markSessionCreationUnknown(CheckoutAttemptId attemptId) {
        try (CheckoutAttemptTransaction attempt =
                            m_checkoutAttempts.loadForUpdate(attemptId)
        ) {
            attempt.markSessionCreationUnknown();
            attempt.commit();
        }
    }

    public void handleWebhook(CCProcessorNotification event) {
        // Step 13a: Verify authenticity before trusting the webhook.
        m_ccprocessor.verifyWebhook(event);

        if (event.code() != CCProcessorEventCode.AUTHORISATION) {
            return;
        }

        try (CheckoutAttemptTransaction attempt =
            m_checkoutAttempts.loadByMerchant(event.merchantReference())
        ) {
            // Step 13b: Make webhook handling idempotent.
            // Providers may deliver the same webhook more than once.
            if (!attempt.recordIfNewOrNoop(event.deduplicationKey())) {
                return; // duplicate event is possible, not an error
            }

            if (!event.success()) {
                // Failed authorization releases the hold.
                CheckoutStaging staging = attempt.getStagingArea();
                staging.rollbackDueToPaymentRejected();
                attempt.commit();
                return;
            }

            // Convert the existing hold into a sale.
            CheckoutStaging staging = attempt.getStagingArea();
            staging.commitToSale(event.pspReference());
            attempt.commit();
        }
    }

    public void expireAbandonedCheckoutAttempts() {
        Instant now = m_clock.instant();
        for (CheckoutAttemptId attemptId
            : m_checkoutAttempts.expiredPaymentPending(now))
        {
            try (CheckoutAttemptTransaction attempt =
                         m_checkoutAttempts.loadForExpiration(attemptId)
            ) {
                CheckoutStaging staging = attempt.getStagingArea();
                staging.rollbackDueToExpiration();
                attempt.commit();
            }
        }
    }

    public CheckoutAttemptTransaction createOrResumeCheckoutAttempt(
            AuthenticatedUser actor, Item item
    ) {
        DatabaseTransaction transaction = m_database.beginTransaction();

        try {
            Optional<CheckoutAttemptRecord> existing =
                m_checkoutAttempts.loadExistingOpenAttempt(
                                         transaction, actor, item.id());

            if (existing.isPresent()) {
                CheckoutAttemptTransaction attempt =
                    new CheckoutAttemptTransaction(
                        transaction, m_checkoutAttempts,
                        m_stagingFactory, existing.get()
                    );
                return attempt;
            }

            return new CheckoutAttemptTransaction(
                transaction, m_checkoutAttempts, m_stagingFactory);
        } catch (RuntimeException ex) {
            transaction.rollbackWithoutThrowing();
            throw ex;
        }
    }
}
