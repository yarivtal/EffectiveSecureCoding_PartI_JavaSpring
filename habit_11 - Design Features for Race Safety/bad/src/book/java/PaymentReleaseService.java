import static com.example.jooq.tables.PaymentDelegates.PAYMENT_DELEGATES;
import static com.example.jooq.tables.Payments.PAYMENTS;
import static com.example.jooq.tables.PendingPayments.PENDING_PAYMENTS;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public final class PaymentReleaseService {
    private final DSLContext m_dsl;
    private final TransactionTemplate m_transactionTemplate;
    private final CurrentUser m_currentUser;

    public PaymentReleaseService(
            DSLContext dsl,
            TransactionTemplate transactionTemplate,
            CurrentUser currentUser
    ) {
        this.m_dsl = dsl;
        this.m_transactionTemplate = transactionTemplate;
        this.m_currentUser = currentUser;
    }

    public void release(PaymentId paymentId) {
        long userId = m_currentUser.requiredUserId();

        m_transactionTemplate.executeWithoutResult(status -> {
            int updated = queuePaymentIfReleasable(paymentId, userId);
            if (updated != 1) {
                throw new AccessDeniedException("Forbidden, not found, or no longer releasable");
            }

            int inserted = insertPendingPayment(paymentId);
            if (inserted != 1) {
                throw new IllegalStateException(
                    "Impossible state: queued payment row was not created after the winning status transition."
                );
            }
        });
    }

    private int queuePaymentIfReleasable(
            PaymentId paymentId,
            long userId
    ) {
        return m_dsl.update(PAYMENTS)
        .set(PAYMENTS.STATUS, "QUEUED")
        .where(PAYMENTS.ID.eq(paymentId.value()))
            .and(PAYMENTS.STATUS.eq("READY_FOR_RELEASE"))
            .and(
                PAYMENTS.OWNER_ID.eq(userId)
                .or(DSL.exists(
                    m_dsl.selectOne()
                    .from(PAYMENT_DELEGATES)
                    .where(PAYMENT_DELEGATES
                                .PAYMENT_ID.eq(paymentId.value()))
                       .and(PAYMENT_DELEGATES.USER_ID.eq(userId))
                )
            )
        )
        .execute();
    }

    private int insertPendingPayment(PaymentId paymentId) {
        return m_dsl.insertInto(
            PENDING_PAYMENTS,
            PENDING_PAYMENTS.PAYMENT_ID,
            PENDING_PAYMENTS.AMOUNT,
            PENDING_PAYMENTS.DESTINATION_ACCOUNT
        )
        .select(
            // Assume payment values are immutable once releasable.
            m_dsl.select(
                DSL.val(paymentId.value()),
                PAYMENTS.AMOUNT,
                PAYMENTS.DESTINATION_ACCOUNT
            )
            .from(PAYMENTS)
            .where(PAYMENTS.ID.eq(paymentId.value()))
        )
        .execute();
    }
}
