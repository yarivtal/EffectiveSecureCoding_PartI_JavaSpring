import static com.example.jooq.tables.PaymentDelegates.PAYMENT_DELEGATES;
import static com.example.jooq.tables.Payments.PAYMENTS;
import static com.example.jooq.tables.PendingPayments.PENDING_PAYMENTS;
import java.math.BigDecimal;
import java.util.UUID;
import org.jooq.DSLContext;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentReleaseController {
    private final DSLContext m_dsl;
    private final CurrentUser m_currentUser;

    public PaymentReleaseController(DSLContext dsl, CurrentUser currentUser) {
        this.m_dsl = dsl;
        this.m_currentUser = currentUser;
    }

    @PostMapping("/payments/{paymentId}/release")
    @PreAuthorize("hasAuthority('PAYMENT_RELEASE')")
    public void release(@PathVariable PaymentId paymentId) {
        long userId = m_currentUser.requiredUserId();

        PaymentRecord payment = m_dsl.select(
            PAYMENTS.ID,
            PAYMENTS.OWNER_ID,
            PAYMENTS.STATUS,
            PAYMENTS.AMOUNT,
            PAYMENTS.DESTINATION_ACCOUNT
        )
            .from(PAYMENTS)
            .where(PAYMENTS.ID.eq(paymentId.value()))
            .fetchOptionalInto(PaymentRecord.class)
            .orElseThrow(() -> new AccessDeniedException("Forbidden or not found"));

        boolean isDelegate = m_dsl.fetchExists(
            m_dsl.selectOne()
                .from(PAYMENT_DELEGATES)
                .where(PAYMENT_DELEGATES.PAYMENT_ID.eq(payment.id()))
                .and(PAYMENT_DELEGATES.USER_ID.eq(userId))
        );

        boolean canRelease = payment.ownerId() == userId || isDelegate;
        if (!canRelease) {
            throw new AccessDeniedException("Forbidden");
        }

        if (!"READY_FOR_RELEASE".equals(payment.status())) {
            throw new IllegalStateException("Payment is not releasable.");
        }

        m_dsl.insertInto(PENDING_PAYMENTS)
            .set(PENDING_PAYMENTS.PAYMENT_ID, payment.id())
            .set(PENDING_PAYMENTS.AMOUNT, payment.amount())
            .set(PENDING_PAYMENTS.DESTINATION_ACCOUNT,
                payment.destinationAccount())
            .execute();

        m_dsl.update(PAYMENTS)
            .set(PAYMENTS.STATUS, "QUEUED")
            .where(PAYMENTS.ID.eq(payment.id()))
            .execute();
    }

    private record PaymentRecord(
            UUID id,
            long ownerId,
            String status,
            BigDecimal amount,
            String destinationAccount
    ) {
    }
}
