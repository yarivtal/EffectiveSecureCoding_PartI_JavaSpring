import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/invoice")
public class InvoiceController {
    private static final Logger LOGGER = LoggerFactory.getLogger(InvoiceController.class);
    private final InvoiceStorage m_invoiceStorage;

    public InvoiceController(InvoiceStorage invoiceStorage) {
        this.m_invoiceStorage = invoiceStorage;
    }

    @PreAuthorize("hasRole('FRONT_DESK')")
    @GetMapping("/search/{guestFullName}/{arrivalDate}")
    public ResponseEntity<Resource> searchInvoice(
            AuthenticatedUser currentUser,
            @PathVariable GuestFullName guestFullName,
            @PathVariable ArrivalDate arrivalDate
    ) {
        Optional<Resource> maybeInvoiceFile = m_invoiceStorage.load(
            guestFullName.exposeUnchecked(),
            arrivalDate.exposeUnchecked()
        );

        if (maybeInvoiceFile.isEmpty()) {
            LOGGER.warn(
                "Failed for guest={}, arrivalDate={}, actor={}",
                guestFullName,
                arrivalDate,
                currentUser.username()
            );
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        LOGGER.info(
            "Succeeded for guest={}, arrivalDate={}, actor={}",
            guestFullName,
            arrivalDate,
            currentUser.username()
        );

        return ResponseEntity.ok(maybeInvoiceFile.get());
    }
}
