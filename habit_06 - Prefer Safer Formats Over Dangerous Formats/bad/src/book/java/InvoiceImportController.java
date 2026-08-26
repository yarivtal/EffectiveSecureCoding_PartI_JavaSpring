import java.io.IOException;
import java.io.ObjectInputStream;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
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
        consumes = "application/x-java-serialized-object")
    public ResponseEntity<Void> importInvoices(
            HttpServletRequest request
    ) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(
            request.getInputStream()
        )) {
            InvoiceImportCommand command =
                (InvoiceImportCommand) input.readObject();

            m_invoiceImportService.importInvoices(command);
            return ResponseEntity.accepted().build();
        }
    }
}
