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
        String input = "x' OR '1'='1";
                Query query = safeQuery(input);
                assertThat(query.sql()).doesNotContain(input);
                assertThat(query.parameters()).containsExactly(input);
    }

    record Query(String sql, java.util.List<String> parameters) { }
    private static String insecureQuery(String invoiceId) { return "select * from invoice where id = '" + invoiceId + "'"; }
    private static Query safeQuery(String invoiceId) { return new Query("select * from invoice where id = ?", java.util.List.of(invoiceId)); }

}
