import java.util.Optional;
import java.time.Instant;

record CheckoutAttemptRecord(
        CheckoutAttemptId id,
        OrderId orderId,
        UserId actorId,
        ItemId itemId,
        Money price,
        Instant expiresAt,
        boolean isFinalized,
        CheckoutAttemptFinalStatus finalStatus,
        Optional<CCProcessorSessionId> ccprocessorSessionId,
        CCProcessorSessionData ccprocessorSessionData,
        CCProcessorMerchantReference merchantReference,
        CCProcessorIdempotencyKey sessionIdempotencyKey
) { }
