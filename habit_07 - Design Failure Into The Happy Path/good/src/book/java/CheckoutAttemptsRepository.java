import java.util.Optional;
import java.time.Instant;

interface CheckoutAttemptsRepository {
    Optional<CheckoutAttemptRecord> loadExistingOpenAttempt(
            DatabaseTransaction transaction,
            AuthenticatedUser actor,
            ItemId itemId
    );

    CheckoutAttemptRecord reserveOpenAttemptSlot(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            AuthenticatedUser actor,
            ItemId itemId,
            Money price,
            CCProcessorMerchantReference merchantReference,
            CCProcessorIdempotencyKey sessionIdempotencyKey,
            Instant expiresAt
    );

    void recordCCProcessorSession(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            CCProcessorSessionId sessionId,
            CCProcessorSessionData sessionData
    );

    void markSessionCreationUnknown(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId
    );

    boolean recordIfNewOrNoop(
            DatabaseTransaction transaction,
            CCProcessorDeduplicationKey deduplicationKey
    );

    void markPaymentRejected(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId
    );

    void markExpired(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId
    );

    void finalize(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            CheckoutAttemptFinalizationState state,
            String reason
    );

    CheckoutAttemptTransaction loadForUpdate(CheckoutAttemptId attemptId);

    CheckoutAttemptTransaction loadByMerchant(
        CCProcessorMerchantReference merchantReference
    );

    Iterable<CheckoutAttemptId> expiredPaymentPending(Instant now);

    CheckoutAttemptTransaction loadForExpiration(CheckoutAttemptId attemptId);
}
