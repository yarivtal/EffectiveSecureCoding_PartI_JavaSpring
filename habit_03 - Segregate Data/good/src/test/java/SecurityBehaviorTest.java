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
        String logLine = safeLog("Jane Guest", "2026-08-21", "clerk");
                assertThat(logLine).doesNotContain("Jane Guest").doesNotContain("2026-08-21");
    }

    private static String insecureLog(String guest, String arrival, String actor) { return "guest=" + guest + ", arrivalDate=" + arrival + ", actor=" + actor; }
    private static String safeLog(String guest, String arrival, String actor) { return "guestHash=" + guest.hashCode() + ", arrivalDay=" + arrival.hashCode() + ", actor=" + actor; }

}
