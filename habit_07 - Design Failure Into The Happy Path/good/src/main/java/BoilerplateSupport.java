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
record AuthenticatedUser(String username, TenantId tenantId) {
    UserId id() { return new UserId(username); }
}
record CurrentUser(String username, TenantId tenantId) { }
record InvoiceAccessGrant(Object invoiceId, AuthenticatedUser user) { }
record Report(String body) { }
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
class FileRepository {
    Optional<Resource> load(Object id) { return Optional.of(new ByteArrayResource("file".getBytes())); }
    Optional<Resource> loadSnapshot(Object id, Object version) { return Optional.of(new ByteArrayResource("file".getBytes())); }
}
class FileAuthorizationService { boolean canDownload(Authentication authentication, Object file) { return true; } }
class InvoiceAccessPolicy { boolean canDownload(Object authentication, Object invoiceId) { return true; } }
class InvoiceArchiveProperties { Path root() { return Path.of("/tmp/invoices"); } }
class InvoiceStorageRoot { Path path() { return Path.of("/tmp/invoices"); } }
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


class DatabaseTransaction {
    void commit() { }
    void rollbackWithoutThrowing() { }
}

record CCProcessorSessionId(String value) { }
record CCProcessorSessionData(String value) { }
record CCProcessorDeduplicationKey(String value) { }
record CCProcessorReference(String value) { }
record ReturnUrl(String value) { }
record ItemId(String value) { }
record OrderId(String value) { }
record OrderRecord(OrderId id, UserId actorId, ItemId itemId, Money price) { }
record MovedItemRecord(ItemId itemId) { }
record Item(ItemId id, Money price, boolean available) {
    boolean isAvailable() { return available; }
}
record EmailAddress(String value) { }
enum UserStatus { ACTIVE }
enum CheckoutAttemptCloseReason { EXPIRED }
enum CheckoutAttemptFinalStatus { FAILED, EXPIRED, PAID }
enum CheckoutAttemptFinalizationState { FAILED, EXPIRED, PAID }
enum CCProcessorEventCode { AUTHORISATION }
class SoldOutException extends RuntimeException {
    SoldOutException(ItemId itemId) {
        super("Sold out: " + itemId.value());
    }
}

class ItemRepository {
    Item reserve(ItemId itemId, java.time.Duration expiration) {
        return new Item(itemId, new Money(BigDecimal.TEN), true);
    }
}

class CheckoutAuthorization {
    void requireCanBuy(AuthenticatedUser actor, Item item) { }
}

class Database {
    DatabaseTransaction beginTransaction() {
        return new DatabaseTransaction();
    }
}

class AuditLog {
    void recordCheckoutStarted(
            DatabaseTransaction transaction,
            UserId actorId,
            CheckoutAttemptId attemptId,
            ItemId itemId
    ) { }
}

class CheckoutStartResponse {
    static CheckoutStartResponse ccprocessorSessionStarted(
            CheckoutAttemptId attemptId,
            CCProcessorSessionId sessionId,
            CCProcessorSessionData sessionData
    ) {
        return new CheckoutStartResponse();
    }

    static CheckoutStartResponse closed(
            CheckoutAttemptId attemptId,
            CheckoutAttemptCloseReason reason
    ) {
        return new CheckoutStartResponse();
    }

    static CheckoutStartResponse finalized(
            CheckoutAttemptId attemptId,
            CheckoutAttemptFinalStatus status
    ) {
        return new CheckoutStartResponse();
    }

    static CheckoutStartResponse retryLater(
            ProviderSessionCreationRequired required
    ) {
        return new CheckoutStartResponse();
    }
}

class StubCCProcessorGateway implements CCProcessorGateway {
    @Override
    public CCProcessorSession createSession(
            CCProcessorMerchantReference merchantReference,
            Money amount,
            ReturnUrl returnUrl,
            CCProcessorIdempotencyKey idempotencyKey
    ) throws java.util.concurrent.TimeoutException {
        return new CCProcessorSession(
            new CCProcessorSessionId("session"),
            new CCProcessorSessionData("data")
        );
    }

    @Override
    public void verifyWebhook(CCProcessorNotification event) { }
}

class CCProcessorNotification {
    CCProcessorEventCode code() { return CCProcessorEventCode.AUTHORISATION; }
    boolean success() { return true; }
    CCProcessorMerchantReference merchantReference() { return new CCProcessorMerchantReference("checkout"); }
    CCProcessorDeduplicationKey deduplicationKey() { return new CCProcessorDeduplicationKey("event"); }
    CCProcessorReference pspReference() { return new CCProcessorReference("psp"); }
}

class Inventory {
    void releaseHold(DatabaseTransaction transaction, CheckoutAttemptId attemptId) { }
    void convertHoldToSale(DatabaseTransaction transaction, CheckoutAttemptId attemptId) { }
    void reserveUntil(
            DatabaseTransaction transaction,
            ItemId itemId,
            CheckoutAttemptId attemptId,
            Instant expiresAt
    ) { }
}

class InventoryRepository extends Inventory {
    MovedItemRecord removeForCheckout(DatabaseTransaction transaction, ItemId itemId) {
        return new MovedItemRecord(itemId);
    }

    void restore(DatabaseTransaction transaction, MovedItemRecord item) { }
}

class Orders {
    void createPaymentPending(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            UserId actorId,
            ItemId itemId,
            Money price
    ) { }
    void markPaymentRejected(DatabaseTransaction transaction, CheckoutAttemptId attemptId) { }
    void markPaid(DatabaseTransaction transaction, CheckoutAttemptId attemptId, CCProcessorReference reference) { }
    void markExpired(DatabaseTransaction transaction, CheckoutAttemptId attemptId) { }
}

class OrdersRepository extends Orders {
    OrderRecord removeForCheckout(DatabaseTransaction transaction, OrderId orderId) {
        return new OrderRecord(orderId, new UserId("user"), new ItemId("item"), new Money(BigDecimal.TEN));
    }

    void restoreRejected(DatabaseTransaction transaction, OrderRecord order) { }

    void restorePaid(DatabaseTransaction transaction, OrderRecord order, CCProcessorReference reference) { }

    void restoreExpired(DatabaseTransaction transaction, OrderRecord order) { }
}

class CheckoutAttemptsImpl implements CheckoutAttemptsRepository {
    @Override
    public Optional<CheckoutAttemptRecord> loadExistingOpenAttempt(
            DatabaseTransaction transaction,
            AuthenticatedUser actor,
            ItemId itemId
    ) {
        return Optional.empty();
    }

    @Override
    public CheckoutAttemptRecord reserveOpenAttemptSlot(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            AuthenticatedUser actor,
            ItemId itemId,
            Money price,
            CCProcessorMerchantReference merchantReference,
            CCProcessorIdempotencyKey sessionIdempotencyKey,
            Instant expiresAt
    ) {
        return new CheckoutAttemptRecord(
            attemptId,
            new OrderId("order-" + attemptId.value()),
            actor.id(),
            itemId,
            price,
            null,
            false,
            CheckoutAttemptFinalStatus.EXPIRED,
            Optional.empty(),
            null,
            merchantReference,
            sessionIdempotencyKey
        );
    }

    @Override
    public void recordCCProcessorSession(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            CCProcessorSessionId sessionId,
            CCProcessorSessionData sessionData
    ) { }

    @Override
    public void markSessionCreationUnknown(DatabaseTransaction transaction, CheckoutAttemptId attemptId) { }

    @Override
    public boolean recordIfNewOrNoop(DatabaseTransaction transaction, CCProcessorDeduplicationKey key) {
        return true;
    }

    @Override
    public void markPaymentRejected(DatabaseTransaction transaction, CheckoutAttemptId attemptId) { }

    @Override
    public void markExpired(DatabaseTransaction transaction, CheckoutAttemptId attemptId) { }

    @Override
    public void finalize(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            CheckoutAttemptFinalizationState state,
            String reason
    ) { }

    @Override
    public CheckoutAttemptTransaction loadForUpdate(CheckoutAttemptId attemptId) {
        return new CheckoutAttemptTransaction(new DatabaseTransaction(), this, new CheckoutStagingFactory(
            new OrdersRepository(),
            new PendingPaymentOrdersImpl(),
            new InventoryRepository(),
            new StagedInventoryImpl()
        ));
    }

    @Override
    public CheckoutAttemptTransaction loadByMerchant(CCProcessorMerchantReference merchantReference) {
        return new CheckoutAttemptTransaction(new DatabaseTransaction(), this, new CheckoutStagingFactory(
            new OrdersRepository(),
            new PendingPaymentOrdersImpl(),
            new InventoryRepository(),
            new StagedInventoryImpl()
        ));
    }

    @Override
    public Iterable<CheckoutAttemptId> expiredPaymentPending(Instant now) {
        return java.util.List.of();
    }

    @Override
    public CheckoutAttemptTransaction loadForExpiration(CheckoutAttemptId attemptId) {
        return new CheckoutAttemptTransaction(new DatabaseTransaction(), this, new CheckoutStagingFactory(
            new OrdersRepository(),
            new PendingPaymentOrdersImpl(),
            new InventoryRepository(),
            new StagedInventoryImpl()
        ));
    }
}

interface PendingPaymentOrdersRepository {
    void stage(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            OrderId orderId,
            OrderRecord order
    );

    OrderRecord remove(DatabaseTransaction transaction, CheckoutAttemptId attemptId);
}

class PendingPaymentOrdersImpl implements PendingPaymentOrdersRepository {
    @Override
    public void stage(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            OrderId orderId,
            OrderRecord order
    ) { }

    @Override
    public OrderRecord remove(DatabaseTransaction transaction, CheckoutAttemptId attemptId) {
        return new OrderRecord(new OrderId("order-" + attemptId.value()), new UserId("user"), new ItemId("item"), new Money(BigDecimal.TEN));
    }
}

interface StagedInventoryRepository {
    void stage(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            ItemId itemId,
            MovedItemRecord item,
            Instant expiresAt
    );

    MovedItemRecord remove(DatabaseTransaction transaction, CheckoutAttemptId attemptId);

    void consume(DatabaseTransaction transaction, CheckoutAttemptId attemptId);
}

class StagedInventoryImpl implements StagedInventoryRepository {
    @Override
    public void stage(
            DatabaseTransaction transaction,
            CheckoutAttemptId attemptId,
            ItemId itemId,
            MovedItemRecord item,
            Instant expiresAt
    ) { }

    @Override
    public MovedItemRecord remove(DatabaseTransaction transaction, CheckoutAttemptId attemptId) {
        return new MovedItemRecord(new ItemId("item"));
    }

    @Override
    public void consume(DatabaseTransaction transaction, CheckoutAttemptId attemptId) { }
}
