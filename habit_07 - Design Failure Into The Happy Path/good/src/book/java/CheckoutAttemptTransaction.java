import java.time.Instant;
import java.util.Optional;

public final class CheckoutAttemptTransaction implements AutoCloseable {
    private final DatabaseTransaction m_transaction;
    private final CheckoutAttemptsRepository m_checkoutAttempts;
    private final CheckoutStagingFactory m_stagingFactory;

    private CheckoutAttemptRecord m_attemptRecord;

    private boolean m_committed = false;

    CheckoutAttemptTransaction(
            DatabaseTransaction transaction,
            CheckoutAttemptsRepository checkoutAttempts,
            CheckoutStagingFactory stagingFactory
    ) {
        this.m_transaction = transaction;
        this.m_checkoutAttempts = checkoutAttempts;
        this.m_stagingFactory = stagingFactory;
    }

    CheckoutAttemptTransaction(
            DatabaseTransaction transaction,
            CheckoutAttemptsRepository checkoutAttempts,
            CheckoutStagingFactory stagingFactory,
            CheckoutAttemptRecord existing
    ) {
        this.m_transaction = transaction;
        this.m_checkoutAttempts = checkoutAttempts;
        this.m_stagingFactory = stagingFactory;
        this.m_attemptRecord = existing;
    }

    public boolean hasExistingAttempt() {
        return m_attemptRecord != null;
    }

    public Optional<CheckoutAttemptId> id() {
        return hasExistingAttempt()
            ? Optional.of(m_attemptRecord.id())
            : Optional.empty();
    }

    public OrderId orderId() {
        return m_attemptRecord.orderId();
    }

    public ItemId itemId() {
        return m_attemptRecord.itemId();
    }

    public UserId actorId() {
        return m_attemptRecord.actorId();
    }

    public boolean isFinalized() {
        return m_attemptRecord.isFinalized();
    }

    public CheckoutAttemptFinalStatus finalStatus() {
        return m_attemptRecord.finalStatus();
    }

    public Optional<CCProcessorSessionId> ccprocessorSessionId() {
        return m_attemptRecord.ccprocessorSessionId();
    }

    public CCProcessorSessionData ccprocessorSessionData() {
        return m_attemptRecord.ccprocessorSessionData();
    }

    public CCProcessorMerchantReference merchantReference() {
        return m_attemptRecord.merchantReference();
    }

    public Money price() {
        return m_attemptRecord.price();
    }

    public Instant expiresAt() {
        return m_attemptRecord.expiresAt();
    }

    public CCProcessorIdempotencyKey sessionIdempotencyKey() {
        return m_attemptRecord.sessionIdempotencyKey();
    }

    public void initWithOpenAttempt(
            CheckoutAttemptId newAttemptId,
            AuthenticatedUser actor,
            Item item,
            CCProcessorMerchantReference merchantReference,
            CCProcessorIdempotencyKey sessionIdempotencyKey,
            Instant expiresAt
    ) {
        if (hasExistingAttempt()) {
            throw new IllegalStateException("Cannot initialize staging for an existing checkout attempt");
        }

        m_attemptRecord = m_checkoutAttempts.reserveOpenAttemptSlot(
            m_transaction,
            newAttemptId,
            actor,
            item.id(),
            item.price(),
            merchantReference,
            sessionIdempotencyKey,
            expiresAt
        );
    }

    public CheckoutStaging getStagingArea() {
        return m_stagingFactory.create(this, m_transaction);
    }

    public void recordCCProcessorSession(CCProcessorSession session) {
        m_checkoutAttempts.recordCCProcessorSession(
            m_transaction,
            m_attemptRecord.id(),
            session.id(),
            session.sessionData()
        );
    }

    public void markSessionCreationUnknown() {
        m_checkoutAttempts.markSessionCreationUnknown(
            m_transaction,
            m_attemptRecord.id()
        );
    }

    public boolean recordIfNewOrNoop(
        CCProcessorDeduplicationKey deduplicationKey
    ) {
        return m_checkoutAttempts.recordIfNewOrNoop(
            m_transaction,
            deduplicationKey
        );
    }

    void finalizeFailed(String reason) {
        m_checkoutAttempts.finalize(m_transaction, m_attemptRecord.id(), CheckoutAttemptFinalizationState.FAILED, reason);
    }

    void finalizeExpired(Instant expiredAt) {
        m_checkoutAttempts.finalize(m_transaction, m_attemptRecord.id(), CheckoutAttemptFinalizationState.EXPIRED, expiredAt.toString());
    }

    void finalizePaid(CCProcessorReference pspReference) {
        m_checkoutAttempts.finalize(m_transaction, m_attemptRecord.id(), CheckoutAttemptFinalizationState.PAID, pspReference.toString());
    }

    public void commit() {
        m_transaction.commit();
        m_committed = true;
    }

    @Override
    public void close() {
        if (!m_committed) {
            m_transaction.rollbackWithoutThrowing();
        }
    }
}
