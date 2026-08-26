import java.util.UUID;

public record InvoiceId(UUID value) {
    public static InvoiceId valueOf(String raw) {
        return new InvoiceId(UUID.fromString(raw));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
