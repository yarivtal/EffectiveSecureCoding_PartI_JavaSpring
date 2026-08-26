import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/profiles")
public class ProfilePageController {
    private final UserProfileRepository m_userProfileRepository;
    private final ProfileHtmlSanitizer m_profileHtmlSanitizer;
    private final ProfilePageTemplate m_profilePageTemplate;

    public ProfilePageController(
            UserProfileRepository userProfileRepository,
            ProfileHtmlSanitizer profileHtmlSanitizer,
            ProfilePageTemplate profilePageTemplate
    ) {
        this.m_userProfileRepository = userProfileRepository;
        this.m_profileHtmlSanitizer = profileHtmlSanitizer;
        this.m_profilePageTemplate = profilePageTemplate;
    }

    @GetMapping(value = "/{userId}",
                                  produces = MediaType.TEXT_HTML_VALUE)
    public String renderProfilePage(@PathVariable UserId userId) {
        UserProfile profile = m_userProfileRepository.load(userId);

        ProfileHtmlSanitizer.SanitizedHtml displayNameHtml = m_profileHtmlSanitizer
            .sanitizeDisplayName(profile.richDisplayName());

        return m_profilePageTemplate.render(displayNameHtml);
    }
}
