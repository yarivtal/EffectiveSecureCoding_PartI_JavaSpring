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
        Map<String, String> request = new HashMap<>();
                request.put("publicDisplayName", "Alice");
                request.put("bio", "Hello");
                request.put("role", "ADMIN");
                Map<String, String> persisted = safeProfileUpdate(request);
                assertThat(persisted).containsOnlyKeys("publicDisplayName", "bio");
    }

    private static Map<String, String> insecureMassAssign(Map<String, String> request) { return new HashMap<>(request); }
    private static Map<String, String> safeProfileUpdate(Map<String, String> request) { Map<String, String> out = new HashMap<>(); out.put("publicDisplayName", request.get("publicDisplayName")); out.put("bio", request.get("bio")); return out; }

}
