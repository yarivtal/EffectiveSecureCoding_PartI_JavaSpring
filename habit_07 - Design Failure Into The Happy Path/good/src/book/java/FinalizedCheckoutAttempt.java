public record FinalizedCheckoutAttempt(
        CheckoutAttemptId attemptId,
        CheckoutAttemptFinalStatus finalStatus
) implements CheckoutSessionStart { }
