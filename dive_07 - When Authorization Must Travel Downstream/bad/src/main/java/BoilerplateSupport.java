/*
 * BOILERPLATE SUPPORT CODE
 *
 * This file is not book content. It exists only so the extracted book snippets
 * can live inside a small, executable project with enough surrounding types to
 * compile demonstrations and tests.
 */

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;

record UserId(String value) { }
record InvoiceNumber(String value) { }
record PaymentId(UUID value) { }
record PaymentReleaseDecision(boolean approved) { }
record StoredProfileImage(UserId userId, ImageType imageType, String extension, byte[] bytes) { }
record FileId(UUID value) { }
record TenantId(String value) { }
record AuthenticatedUser(String username, TenantId tenantId) { }
record CurrentUser(String username, TenantId tenantId) { }
record InvoiceAccessGrant(Object invoiceId, AuthenticatedUser user) { }
record Report(String body) { }
record ReportId(String value) { }
record ReportSummary(String title, ReportType type) { }
record ReportDetails(ReportId id, String title, ReportType type, String body) { }
record Money(BigDecimal amount) { }
record FileShare(UUID fileId, String recipientUserId) { }

enum ImageType {
    PNG("image/png", "png"), JPEG("image/jpeg", "jpg", "jpeg"), WEBP("image/webp", "webp"), UNKNOWN("application/octet-stream");

    private final String contentType;
    private final java.util.Set<String> extensions;

    ImageType(String contentType, String... extensions) {
        this.contentType = contentType;
        this.extensions = java.util.Set.of(extensions);
    }

    String contentType() { return contentType; }
    boolean acceptsExtension(String extension) { return extensions.contains(extension); }
}

class ProfileTextValidation {
    static boolean isProblematicUnicode(int codePoint) { return Character.isISOControl(codePoint); }
}

class UserRepository {
    <T> T loadProfile(long userId) { return null; }
}

class ProfileService {
    UserId userIdFrom(Authentication authentication) { return new UserId(authentication == null ? "anonymous" : authentication.getName()); }
}

class ProfileRepository {
    final Map<String, String> lastProfileFields = new HashMap<>();
    UserId lastUserId;
    Object lastImage;
    Object lastPublicDisplayName;
    Object lastBio;

    void updateProfile(UserId userId, Map<String, String> fields) {
        lastUserId = userId;
        lastProfileFields.clear();
        lastProfileFields.putAll(fields);
    }

    void updatePublicProfile(UserId userId, Object publicDisplayName, Object bio) {
        lastUserId = userId;
        lastPublicDisplayName = publicDisplayName;
        lastBio = bio;
    }

    void updateProfileImage(UserId userId, Object image) {
        lastUserId = userId;
        lastImage = image;
    }
}

class ProfileImageStorage {
    StoredProfileImage save(UserId userId, ImageType type, String extension, byte[] bytes) {
        return new StoredProfileImage(userId, type, extension, bytes);
    }

    void save(Object image) { }
}

class ImageTypeDetector {
    ImageType detect(byte[] bytes) {
        if (bytes.length >= 8 && bytes[0] == (byte) 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G') {
            return ImageType.PNG;
        }
        if (bytes.length >= 3 && bytes[0] == (byte) 0xff && bytes[1] == (byte) 0xd8 && bytes[2] == (byte) 0xff) {
            return ImageType.JPEG;
        }
        return ImageType.UNKNOWN;
    }
}

class InvoiceRepository { }
class PaymentRepository { }
class PaymentAuthorizationService { boolean canRelease(Authentication a, Object p) { return true; } }
class PaymentLedger { void record(Object event) { } }
class PaymentGateway { void release(Object payment) { } }
class ReportRepository {
    java.util.List<ReportSummary> findVisibleReports(AuthorizedReportAccess access) {
        return java.util.Arrays.stream(ReportType.values())
            .filter(access::allows)
            .map(type -> new ReportSummary(type.name().toLowerCase(), type))
            .toList();
    }

    Optional<ReportType> findTypeById(ReportId reportId) {
        return Optional.of(ReportType.OPERATIONAL);
    }

    ReportDetails findReport(ReportId reportId) {
        return new ReportDetails(reportId, "operational", ReportType.OPERATIONAL, "report details");
    }

    ReportDetails findReport(ReportId reportId, AuthorizedReportAccess access) {
        ReportType type = ReportType.OPERATIONAL;
        if (!access.allows(type)) {
            throw new org.springframework.security.access.AccessDeniedException("Forbidden");
        }
        return new ReportDetails(reportId, "operational", type, "report details");
    }
}
class FileRepository {
    Optional<Resource> load(Object id) { return Optional.of(new ByteArrayResource("file".getBytes())); }
    Optional<Resource> loadSnapshot(Object id, Object version) { return Optional.of(new ByteArrayResource("file".getBytes())); }
}
class FileAuthorizationService { boolean canDownload(Authentication authentication, Object file) { return true; } }
class InvoiceAccessPolicy { boolean canDownload(Object authentication, Object invoiceId) { return true; } }
class InvoiceArchiveProperties { Path root() { return Path.of("/tmp/invoices"); } }
class InvoiceStorageRoot { Path path() { return Path.of("/tmp/invoices"); } }
class Clock { Instant instant() { return Instant.now(); } }
class UploadRateLimiter { void checkAllowed(Object context) { } }
class AntivirusScanner { void assertClean(byte[] bytes) { } }
class ImageMetadataStripper { byte[] strip(byte[] bytes) { return bytes; } }
class ProfileImageDimensions { static ProfileImageDimensions from(byte[] bytes) { return new ProfileImageDimensions(); } }
class InvoiceImportService { void importRows(Object request) { } }
class UserDetailsParser { <T> T parse(String raw) throws IOException { return null; } }
class ObjectMapper { <T> T readValue(String raw, Class<T> type) throws IOException { throw new IOException("stub"); } }
class ChatSummaryService { String summarize(String text) { return text; } }
class HtmlSanitizer { String sanitize(String raw) { return raw.replace("<script>", "").replace("</script>", ""); } }
class TemplateRenderer { String render(Object value) { return String.valueOf(value); } }
