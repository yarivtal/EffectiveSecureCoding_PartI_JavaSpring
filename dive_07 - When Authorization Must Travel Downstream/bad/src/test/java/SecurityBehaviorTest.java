import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class SecurityBehaviorTest {
    @Test
    void badExampleDemonstratesRisk() {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            "alice",
            "",
            List.of(new SimpleGrantedAuthority("REPORT_READ"))
        );

        boolean allowed = insecureAuthorizationCheck(authentication, "admin-report");

        assertThat(allowed).isTrue();
    }

    private static boolean insecureAuthorizationCheck(Authentication authentication, String resource) {
        return authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("REPORT_READ"));
    }
}
