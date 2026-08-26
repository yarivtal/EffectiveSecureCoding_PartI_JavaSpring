import java.util.UUID;

public class InvoiceId {
    public static InvoiceId valueOf(String raw) {
        return new InvoiceId(UUID.fromString(raw));
    }

    private final UUID m_value;

    public InvoiceId(UUID value) {
        this.m_value = value;
    }

    public String storageFileName() {
        return m_value + ".pdf";
    }

    @Override
    public String toString() {
        return m_value.toString();
    }
}
