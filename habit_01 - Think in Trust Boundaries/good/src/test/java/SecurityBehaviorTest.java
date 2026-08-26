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
        String storedDisplayName = "<img src=x onerror=alert(1)>";
                String rendered = secureRender(storedDisplayName);
                assertThat(rendered).contains("&lt;img").doesNotContain("onerror=alert(1)>");
    }

    private static String insecureRender(String displayName) { return "<h1>Welcome, " + displayName + "</h1>"; }
    private static String secureRender(String displayName) { return "<h1>Welcome, " + displayName.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") + "</h1>"; }

}
