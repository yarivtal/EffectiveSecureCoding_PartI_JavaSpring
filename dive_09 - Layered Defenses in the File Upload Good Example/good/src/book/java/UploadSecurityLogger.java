import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class UploadSecurityLogger {
    private static final Logger LOGGER = LoggerFactory.getLogger(UploadSecurityLogger.class);

    private UploadSecurityLogger() {
    }

    public static void acceptedProfileImage(
            AuthenticatedUser user,
            ProfileImageId imageId,
            AcceptedProfileImage image
    ) {
        LOGGER.atInfo()
            .setMessage("Accepted profile image upload")
            .addKeyValue("userId", user.id())
            .addKeyValue("imageId", imageId)
            .addKeyValue("detectedMediaType", image.detectedMediaType())
            .addKeyValue("sizeBytes", image.sizeBytes())
            .log();
    }


    public static void rejectedProfileImage(
            AuthenticatedUser user,
            MissingUploadMetadataException exception
    ) {
        LOGGER.atWarn()
            .setMessage("Rejected profile image upload")
            .addKeyValue("userId", user.id())
            .addKeyValue("reason", "missing_upload_metadata")
            .log();
    }

    public static void rejectedProfileImage(
            AuthenticatedUser user,
            RejectedUploadException exception
    ) {
        LOGGER.atWarn()
            .setMessage("Rejected profile image upload")
            .addKeyValue("userId", user.id())
            .addKeyValue("reason", exception.reason())
            .addKeyValue("originalFilename", exception.originalFilename())
            .addKeyValue("declaredContentType", exception.declaredContentType())
            .addKeyValue("detectedMediaType", exception.detectedMediaType().orElse("absent"))
            .log();
    }

    // ... additional logging methods not shown for brevity
}
