public record ProviderSessionCreationRequired(
        CheckoutAttemptId attemptId,
        CCProcessorMerchantReference merchantReference,
        Money price,
        CCProcessorIdempotencyKey sessionIdempotencyKey
) implements CheckoutSessionStart { }
