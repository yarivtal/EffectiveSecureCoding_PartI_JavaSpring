import static com.example.jooq.tables.InvoiceAccessGrants.INVOICE_ACCESS_GRANTS;
import static com.example.jooq.tables.Invoices.INVOICES;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.selectOne;
import java.util.NoSuchElementException;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.boxedpath.PathSandbox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class InvoiceDownloadService {
    private static final Logger LOGGER = LoggerFactory.getLogger(InvoiceDownloadService.class);

    private final DSLContext m_dsl;
    private static final PathSandbox INVOICE_ARCHIVE_ROOT =
        PathSandbox.boxroot("/srv/saas/invoices/");

    public InvoiceDownloadService(DSLContext dsl) {
        this.m_dsl = dsl;
    }
    public Resource load(UserId userId, InvoiceId invoiceId) {
        InvoiceStorageLocation storageKey =
            m_dsl.select(
                INVOICES.STORAGE_YEAR,
                INVOICES.STORAGE_MONTH,
                INVOICES.STORAGE_NAME_PART_A,
                INVOICES.STORAGE_NAME_PART_B
            )
            .from(INVOICES)
            .where(INVOICES.ID.eq(invoiceId.value()))
                .and(InvoiceAccessPolicy.canDownloadInvoice(userId))
            .fetchOptional(r -> new InvoiceStorageLocation(
                new InvoiceYear(r.get(INVOICES.STORAGE_YEAR)),
                new InvoiceMonth(r.get(INVOICES.STORAGE_MONTH)),
                r.get(INVOICES.STORAGE_NAME_PART_A),
                r.get(INVOICES.STORAGE_NAME_PART_B)
            ))
            .orElseThrow(() -> new NoSuchElementException("Invoice not found."));

        String fileName = storageKey.uuid1()
                        + "_" + storageKey.uuid2() + ".pdf";
        BoxedPath invoiceFile =
            INVOICE_ARCHIVE_ROOT
            .resolve(storageKey.yearFolderName())
            .resolve(storageKey.monthFolderName())
            .resolve(fileName);

        Resource resource = new FileSystemResource(invoiceFile);
        if (!resource.exists() || !resource.isReadable()) {
            throw new NoSuchElementException("Invoice file not found.");
        }

        LOGGER.atInfo()
            .addKeyValue("user_id", userId)
            .addKeyValue("invoice_id", invoiceId)
            .addKeyValue("storage_year", storageKey.year())
            .addKeyValue("storage_month", storageKey.month())
            .log("invoice_downloaded");

        return resource;
    }
}
