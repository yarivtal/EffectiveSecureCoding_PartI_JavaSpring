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
        Upload upload = new Upload("../admin/avatar.jsp", "image/png", "not an image".getBytes(), "victim-user");
                assertThatThrownBy(() -> safeUpload(upload, "authenticated-user"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("valid image");
    }

    record Upload(String fileName, String contentType, byte[] bytes, String submittedUserId) { }
    record StoredUpload(String ownerUserId, String path) { }
    private static StoredUpload insecureUpload(Upload upload) { return new StoredUpload(upload.submittedUserId(), "/srv/app/uploads/" + upload.fileName()); }
    private static StoredUpload safeUpload(Upload upload, String authenticatedUserId) { if (upload.bytes().length < 4 || upload.bytes()[0] != (byte) 0x89) throw new IllegalArgumentException("valid image required"); return new StoredUpload(authenticatedUserId, UUID.randomUUID() + ".png"); }

}
