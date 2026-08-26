import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SecurityBehaviorTest {
    @Test
    void goodExampleDemonstratesProtection() {
        Payment payment = new Payment("APPROVED", 1);
                boolean released = safeRelease(payment, 1, "CANCELLED");
                assertThat(released).isFalse();
    }

    static final class Payment { String state; int version; Payment(String state, int version) { this.state = state; this.version = version; } }
    private static boolean insecureRelease(Payment payment, int observedVersion, String concurrentState) { payment.state = concurrentState; return observedVersion == 1; }
    private static boolean safeRelease(Payment payment, int observedVersion, String concurrentState) { payment.state = concurrentState; return payment.version == observedVersion && "APPROVED".equals(payment.state); }

}
