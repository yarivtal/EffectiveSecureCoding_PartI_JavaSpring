import java.util.UUID;

public record InvoiceId(UUID value) {
    public static InvoiceId valueOf(String raw) {
        return new InvoiceId(CanonicalUuidParser.parse(raw, "invoice id"));
    }
}
