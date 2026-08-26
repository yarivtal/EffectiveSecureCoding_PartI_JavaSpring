import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentReleaseController {
    private final PaymentReleaseService m_paymentReleaseService;

    public PaymentReleaseController(PaymentReleaseService paymentReleaseService) {
        this.m_paymentReleaseService = paymentReleaseService;
    }

    @PostMapping("/payments/{paymentId}/release")
    @PreAuthorize("hasAuthority('PAYMENT_RELEASE')")
    public void release(@PathVariable PaymentId paymentId) {
        m_paymentReleaseService.release(paymentId);
    }
}
