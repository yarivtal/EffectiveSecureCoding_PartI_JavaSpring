import java.io.IOException;
import java.util.UUID;
import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.boxedpath.PathSandbox;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ProfileController {
    private static final PathSandbox UPLOAD_ROOT =
        PathSandbox.boxroot("/srv/app/uploads/profile-images");

    private final ProfileRepository m_profileRepository;
    private final ProfileImageStorage m_profileImageStorage;

    public ProfileController(
            ProfileRepository profileRepository,
            ProfileImageStorage profileImageStorage
    ) {
        this.m_profileRepository = profileRepository;
        this.m_profileImageStorage = profileImageStorage;
    }

    @PostMapping("/profile/image")
    public ResponseEntity<Void> uploadProfileImage(
            @RequestParam UUID userId,
            @RequestParam MultipartFile image
    ) throws IOException {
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
