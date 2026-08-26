import java.time.LocalDate;
import java.util.Optional;
import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.boxedpath.PathSandbox;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

public final class InvoiceStorage {
    private static final PathSandbox INVOICE_ARCHIVE_ROOT =
            PathSandbox.boxroot("/var/www/generated/");

    public Optional<Resource> load(
                String guestFullName,
                LocalDate arrivalDate
    ) {
        BoxedPath invoiceFile = INVOICE_ARCHIVE_ROOT
                .resolve(guestFullName)
                .resolve(arrivalDate.toString())
                .resolve("invoice.pdf");

        Resource resource = new FileSystemResource(invoiceFile);
        if (!resource.exists()) {
            return Optional.empty();
        }

        return Optional.of(resource);
    }
}
