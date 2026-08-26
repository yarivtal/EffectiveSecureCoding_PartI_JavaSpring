public record ExistingStartedSession(
        CheckoutAttemptId attemptId,
        CCProcessorSessionId sessionId,
        CCProcessorSessionData sessionData
) implements CheckoutSessionStart { }
