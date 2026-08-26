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
        String untrusted = "<script>alert(1)</script>";
                assertThat(safeEcho(untrusted)).doesNotContain("<script>");
    }

    private static String insecureEcho(String value) { return value; }
    private static String safeEcho(String value) { return value.replace("<", "&lt;").replace(">", "&gt;"); }

}
