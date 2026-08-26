import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class SecurityBehaviorTest {
    @Test
    void goodExampleDemonstratesProtection() {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            "alice",
            "",
            List.of(new SimpleGrantedAuthority("REPORT_READ"))
        );

        boolean allowed = safeAuthorizationCheck(authentication, "admin-report");

        assertThat(allowed).isFalse();
    }

    private static boolean safeAuthorizationCheck(Authentication authentication, String resource) {
        boolean canReadReports = authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("REPORT_READ"));
        boolean canReadAdminReports = authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ADMIN_REPORT_READ"));
        return canReadReports && canReadAdminReports;
    }
}
