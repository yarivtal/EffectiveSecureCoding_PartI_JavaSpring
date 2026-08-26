import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record InvoiceImportRowRequest(
        @NotBlank
        @Size(max = 40)
        String invoiceNumber,

        @Positive
        long amountInCents
) {
    public InvoiceImportRow toCommandRow() {
        return new InvoiceImportRow(invoiceNumber, amountInCents);
    }
}
