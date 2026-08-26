import java.util.UUID;

public record PaymentId(UUID value) {
    public static PaymentId valueOf(String raw) {
        return new PaymentId(UUID.fromString(raw));
    }
}
