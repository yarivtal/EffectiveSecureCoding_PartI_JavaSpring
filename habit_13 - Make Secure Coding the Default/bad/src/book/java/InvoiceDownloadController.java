import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/invoices")
public class InvoiceDownloadController {
    private final InvoiceDownloadService m_invoiceDownloadService;

    public InvoiceDownloadController(InvoiceDownloadService invoiceDownloadService) {
        this.m_invoiceDownloadService = invoiceDownloadService;
    }
    @GetMapping("/{invoiceId}")
    @PreAuthorize("@invoiceAccessPolicy.canDownload(authentication, #invoiceId)")
    // Handles authorized downloading of invoice PDF files.
    public ResponseEntity<Resource> downloadInvoice(
            Authentication authentication,
            @PathVariable InvoiceId invoiceId
    ) {
        UserId userId =
            CurrentUserExtractor.userIdFrom(authentication);
        Resource invoice =
            m_invoiceDownloadService.load(userId, invoiceId);

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .cacheControl(CacheControl.noStore())
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                    .filename("invoice-" + invoiceId.value() + ".pdf")
                    .build()
                    .toString()
            )
            .body(invoice);
    }
}
