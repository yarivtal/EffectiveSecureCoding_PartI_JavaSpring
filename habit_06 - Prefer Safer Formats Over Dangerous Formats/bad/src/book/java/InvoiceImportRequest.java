import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record InvoiceImportRequest(
        @NotEmpty
        @Size(max = 500)
        List<@Valid InvoiceImportRowRequest> rows,

        @NotNull
        ImportMode importMode
) {
    public InvoiceImportCommand toCommand() {
        return new InvoiceImportCommand(
            rows.stream()
                .map(InvoiceImportRowRequest::toCommandRow)
                .toList(),
            importMode
        );
    }
}
