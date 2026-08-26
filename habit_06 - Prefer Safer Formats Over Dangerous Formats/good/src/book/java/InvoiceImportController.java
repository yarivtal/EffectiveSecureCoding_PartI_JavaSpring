import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InvoiceImportController {
    private final InvoiceImportService m_invoiceImportService;

    public InvoiceImportController(InvoiceImportService invoiceImportService) {
        this.m_invoiceImportService = invoiceImportService;
    }

    @PostMapping(
        value = "/invoice-imports",
        consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> importInvoices(
            @Valid @RequestBody InvoiceImportRequest request
    ) {
        m_invoiceImportService.importInvoices(request.toCommand());
        return ResponseEntity.accepted().build();
    }
}
