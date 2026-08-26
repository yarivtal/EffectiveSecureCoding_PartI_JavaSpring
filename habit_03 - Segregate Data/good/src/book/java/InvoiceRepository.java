import java.util.Optional;

public interface InvoiceRepository {
    Optional<InvoiceId> findInvoiceIdByGuestAndArrivalDate(
            GuestFullName guestFullName,
            ArrivalDate arrivalDate
    );

    Optional<InvoiceId> findByInvoiceId(
            InvoiceId invoiceId
    );
}
