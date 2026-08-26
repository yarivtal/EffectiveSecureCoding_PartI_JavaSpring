import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ProfileController {
    private static final Logger LOGGER =
        LoggerFactory.getLogger(ProfileController.class);

    private static final long MAX_PROFILE_IMAGE_BYTES = 2_000_000;
    private static final Set<ImageType> ACCEPTED_IMAGE_TYPES = Set.of(
        ImageType.PNG,
        ImageType.JPEG,
        ImageType.WEBP
    );

    private final ProfileService m_profileService;
    private final ProfileRepository m_profileRepository;
    private final ProfileImageStorage m_profileImageStorage;
    private final ImageTypeDetector m_imageTypeDetector;

    public ProfileController(
            ProfileService profileService,
            ProfileRepository profileRepository,
            ProfileImageStorage profileImageStorage,
            ImageTypeDetector imageTypeDetector
    ) {
        this.m_profileService = profileService;
        this.m_profileRepository = profileRepository;
        this.m_profileImageStorage = profileImageStorage;
        this.m_imageTypeDetector = imageTypeDetector;
    }

    @PostMapping("/profile/image")
    @PreAuthorize("hasAuthority('PROFILE_IMAGE_WRITE')")
    public ResponseEntity<Void> uploadProfileImage(
            Authentication authentication,
            @RequestParam MultipartFile image
    ) throws IOException {
        UserId userId = m_profileService.userIdFrom(authentication);

        if (image.isEmpty()) {
            LOGGER.atWarn()
                .addKeyValue("reason", "profile_image_missing")
                .addKeyValue("user_id", userId)
                .log("profile_image_upload_rejected");
            throw new IllegalArgumentException("Profile image is required.");
        }

        if (image.getSize() > MAX_PROFILE_IMAGE_BYTES) {
            LOGGER.atWarn()
                .addKeyValue("reason", "profile_image_too_large")
                .addKeyValue("user_id", userId)
                .addKeyValue("size_bytes", image.getSize())
                .log("profile_image_upload_rejected");
            throw new IllegalArgumentException("Profile image is too large.");
        }

        byte[] imageBytes = image.getBytes();
        assert imageBytes.length == image.getSize() : "MultipartFile size should match bytes read.";

        String extension = extensionFrom(
            image.getOriginalFilename(), userId
        );

        ImageType detectedType = validateAndDetectImageType(
            image, imageBytes, extension, userId
        );

        StoredProfileImage storedImage = m_profileImageStorage.save(
            userId, detectedType, extension, imageBytes
        );

        m_profileRepository.updateProfileImage(
            userId, storedImage
        );

        LOGGER.atInfo()
            .addKeyValue("user_id", userId)
            .addKeyValue("image_type", detectedType)
            .addKeyValue("submitted_extension", extension)
            .addKeyValue("size_bytes", imageBytes.length)
            .log("profile_image_uploaded");

        return ResponseEntity.noContent().build();
    }

    private ImageType validateAndDetectImageType(
            MultipartFile image,
            byte[] imageBytes,
            String submittedExtension,
            UserId userId
    ) {
        ImageType detectedType = m_imageTypeDetector.detect(imageBytes);
        if (!ACCEPTED_IMAGE_TYPES.contains(detectedType)) {
            LOGGER.atWarn()
                .addKeyValue("reason", "unsupported_profile_image_type")
                .addKeyValue("user_id", userId)
                .addKeyValue("detected_image_type", detectedType)
                .addKeyValue("size_bytes", imageBytes.length)
                .log("profile_image_upload_rejected");
            throw new IllegalArgumentException("Unsupported profile image type.");
        }

        if (!detectedType.acceptsExtension(submittedExtension)) {
            LOGGER.atWarn()
                .addKeyValue("reason", "image_extension_type_mismatch")
                .addKeyValue("user_id", userId)
                .addKeyValue("submitted_extension", submittedExtension)
                .addKeyValue("detected_image_type", detectedType)
                .log("profile_image_upload_rejected");
            throw new IllegalArgumentException("Filename extension does not match image type.");
        }

        String typeByBrowser = image.getContentType();
        if (!detectedType.contentType().equalsIgnoreCase(typeByBrowser)
        ) {
            LOGGER.atWarn()
                .addKeyValue("reason", "content_type_mismatch")
                .addKeyValue("user_id", userId)
                .addKeyValue("browser_type", typeByBrowser)
                .addKeyValue("detected_type", detectedType.contentType())
                .log("profile_image_upload_rejected");
            throw new IllegalArgumentException("Submitted content type does not match image bytes.");
        }

        return detectedType;
    }

    private static String extensionFrom(
            String originalFileName,
            UserId userId
    ) {
        if (originalFileName == null || originalFileName.isBlank()) {
            LOGGER.atWarn()
                .addKeyValue("reason", "missing_original_filename")
                .addKeyValue("user_id", userId)
                .log("profile_image_upload_rejected");
            throw new IllegalArgumentException(
                "Submitted filename is required."
            );
        }

        int extensionStart = originalFileName.lastIndexOf('.');

        if (extensionStart < 1
                || extensionStart == originalFileName.length() - 1) {
            LOGGER.atWarn()
                .addKeyValue("reason", "missing_filename_extension")
                .addKeyValue("user_id", userId)
                .addKeyValue("filename_length", originalFileName.length())
                .log("profile_image_upload_rejected");
            throw new IllegalArgumentException("Filename must include an extension.");
        }

        return originalFileName.substring(extensionStart + 1)
            .toLowerCase(Locale.ROOT);
    }
}
