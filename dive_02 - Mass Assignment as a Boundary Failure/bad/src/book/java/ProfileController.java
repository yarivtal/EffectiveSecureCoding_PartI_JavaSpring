import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.boxedpath.PathSandbox;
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

    private static final PathSandbox UPLOAD_ROOT =
        PathSandbox.boxroot("/srv/app/uploads/profile-images");

    private final ProfileService m_profileService;
    private final ProfileRepository m_profileRepository;

    public ProfileController(
            ProfileService profileService,
            ProfileRepository profileRepository
    ) {
        this.m_profileService = profileService;
        this.m_profileRepository = profileRepository;
    }

    @PostMapping("/profile")
    @PreAuthorize("hasAuthority('PROFILE_WRITE')")
    public ResponseEntity<Void> updateProfile(
            Authentication authentication,
            @RequestParam Map<String, String> profileFields
    ) {
        UserId userId = m_profileService.userIdFrom(authentication);

        LOGGER.atInfo()
            .addKeyValue("public_display_name",
                profileFields.get("publicDisplayName"))
            .addKeyValue("user_id", userId)
            .log("user_profile_update_requested");

        m_profileRepository.updateProfile(
            userId, profileFields
        );

        return ResponseEntity.noContent().build();
    }

    // Prototype from {{Treat External Input as Hostile Until Validated}}:
    public ResponseEntity<Void> uploadProfileImage(
            @RequestParam UUID userId,
            @RequestParam MultipartFile image
    ) throws IOException {
        //...
        // Updates the imagePath field of the authenticated user's
        // profile through a narrow image-update method:
        // m_profileRepository.updateProfileImage(userId, destination);
        String originalFileName = image.getOriginalFilename();
        String contentType = image.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only images are allowed.");
        }

        BoxedPath destination = UPLOAD_ROOT
            .resolve(userId.toString())
            .resolve(originalFileName);
        image.transferTo(destination);

        // Updates the imagePath field of the selected profile.
        m_profileRepository.updateProfileImage(
            userId,
            destination.toString()
        );

        return ResponseEntity.noContent().build();
    }
}
