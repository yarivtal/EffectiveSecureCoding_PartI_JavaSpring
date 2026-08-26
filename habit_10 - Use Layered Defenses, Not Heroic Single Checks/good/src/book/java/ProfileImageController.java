import java.io.IOException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/profile")
public class ProfileImageController {
    private final ProfileImageUploadService m_profileImageUploadService;

    public ProfileImageController(ProfileImageUploadService profileImageUploadService) {
        this.m_profileImageUploadService = profileImageUploadService;
    }

    @PostMapping("/image")
    @PreAuthorize("hasAuthority('profile.image.write')")
    public ResponseEntity<Void> uploadProfileImage(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam MultipartFile file
    ) throws IOException {
        AcceptedProfileImage image = AcceptedProfileImage.from(file);
        m_profileImageUploadService.assignProfileImage(user, image);
        return ResponseEntity.ok().build();
    }
}
