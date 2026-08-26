import static com.example.jooq.tables.Invoices.INVOICES;
import static com.example.jooq.tables.InvoiceAccessGrants.INVOICE_ACCESS_GRANTS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.selectOne;

import org.jooq.Condition;
import org.jooq.DSLContext;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class InvoiceAccessPolicy {
    private final DSLContext m_dsl;

    public InvoiceAccessPolicy(DSLContext dsl) {
        this.m_dsl = dsl;
    }
    public boolean canDownload(
            Authentication authentication,
            InvoiceId invoiceId
    ) {
        UserId userId =
            CurrentUserExtractor.userIdFrom(authentication);

        return m_dsl.fetchExists(
            selectOne()
            .from(INVOICES)
            .where(INVOICES.ID.eq(invoiceId.value()))
                .and(canDownloadInvoice(userId))
        );
    }

    public static Condition canDownloadInvoice(
        UserId userId
    ) {
        return INVOICES.CLIENT_USER_ID.eq(userId.value())
        .or(exists(
            selectOne()
            .from(INVOICE_ACCESS_GRANTS)
            .where(INVOICE_ACCESS_GRANTS.INVOICE_ID.eq(INVOICES.ID))
                .and(INVOICE_ACCESS_GRANTS.USER_ID.eq(userId.value()))
        ));
    }
}
