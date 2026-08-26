import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/invoice")
public class InvoiceController {
    private static final Logger LOGGER = LoggerFactory.getLogger(InvoiceController.class);

    private final InvoiceRepository m_invoiceRepository;
    private final InvoiceStorage m_invoiceStorage;

    public InvoiceController(
            InvoiceRepository invoiceRepository,
            InvoiceStorage invoiceStorage
    ) {
        this.m_invoiceRepository = invoiceRepository;
        this.m_invoiceStorage = invoiceStorage;
    }

    @PreAuthorize("hasRole('FRONT_DESK')")
    @PostMapping("/search")
    public ResponseEntity<InvoiceSearchResponse> searchInvoice(
            AuthenticatedUser currentUser,
            @RequestBody InvoiceSearchRequest request
    ) {
        LOGGER.atInfo()
            .addKeyValue("guest", request.guestFullName())
            .addKeyValue("arrivalDate", request.arrivalDate())
            .addKeyValue("actor", currentUser.username())
            .log("Invoice search requested");

        Optional<InvoiceId> maybeInvoiceId = m_invoiceRepository
            .findInvoiceIdByGuestAndArrivalDate(
                request.guestFullName(),
                request.arrivalDate()
            );
        if (maybeInvoiceId.isEmpty()) {
            LOGGER.atWarn()
                .addKeyValue("guest", request.guestFullName())
                .addKeyValue("arrivalDate", request.arrivalDate())
                .addKeyValue("actor", currentUser.username())
                .log("Invoice search failed");
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        InvoiceId invoiceId = maybeInvoiceId.get();

        LOGGER.atInfo()
            .addKeyValue("invoiceId", invoiceId)
            .addKeyValue("actor", currentUser.username())
            .log("Invoice search succeeded");

        return ResponseEntity.ok(new InvoiceSearchResponse(invoiceId));
    }

    @PreAuthorize("hasRole('FRONT_DESK')")
    @GetMapping("/{invoiceId}")
    public ResponseEntity<Resource> downloadInvoice(
            @PathVariable InvoiceId invoiceId
    ) {
        InvoiceId foundInvoiceId = m_invoiceRepository
            .findByInvoiceId(invoiceId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Resource invoiceFile = m_invoiceStorage.load(foundInvoiceId);
        return ResponseEntity.ok(invoiceFile);
    }
}
