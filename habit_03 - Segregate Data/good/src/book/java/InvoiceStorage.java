import java.time.LocalDate;
import java.util.Optional;
import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.boxedpath.PathSandbox;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

public final class InvoiceStorage {
    private static final PathSandbox INVOICE_ARCHIVE_ROOT =
                    PathSandbox.boxroot("/srv/app/private-invoices");

    public Resource load(InvoiceId invoiceId) {
        BoxedPath invoiceFile =
            INVOICE_ARCHIVE_ROOT.resolve(invoiceId.storageFileName());
        return new FileSystemResource(invoiceFile);
    }
}
