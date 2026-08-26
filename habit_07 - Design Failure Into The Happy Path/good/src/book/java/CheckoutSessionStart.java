public sealed interface CheckoutSessionStart
        permits ExistingStartedSession,
                ProviderSessionCreationRequired,
                FinalizedCheckoutAttempt { }
