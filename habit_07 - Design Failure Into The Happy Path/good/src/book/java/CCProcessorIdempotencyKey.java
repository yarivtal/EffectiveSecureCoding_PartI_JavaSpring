public record CCProcessorIdempotencyKey(String value) {
    public static CCProcessorIdempotencyKey forCreateSession(
            CheckoutAttemptId attemptId
    ) {
        return new CCProcessorIdempotencyKey(
            "CCProcessor-create-session-" + attemptId
        );
    }
}
