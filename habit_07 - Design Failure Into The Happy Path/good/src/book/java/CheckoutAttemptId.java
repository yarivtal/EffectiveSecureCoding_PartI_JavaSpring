import java.util.UUID;

public record CheckoutAttemptId(UUID value) {
    public static CheckoutAttemptId newRandom() {
        return new CheckoutAttemptId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value().toString();
    }
}
