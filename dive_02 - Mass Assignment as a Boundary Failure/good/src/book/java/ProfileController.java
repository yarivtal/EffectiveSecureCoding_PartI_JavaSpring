import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProfileController {
    private static final Logger LOGGER =
        LoggerFactory.getLogger(ProfileController.class);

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
            @RequestBody UpdateProfileRequest request
    ) {
        UserId userId = m_profileService.userIdFrom(authentication);

        LOGGER.atInfo()
            .addKeyValue("public_display_name",
                request.publicDisplayName())
            .addKeyValue("user_id", userId)
            .log("user_profile_update_requested");

        m_profileRepository.updatePublicProfile(
            userId, request.publicDisplayName(), request.bio()
        );

        return ResponseEntity.noContent().build();
    }
}
