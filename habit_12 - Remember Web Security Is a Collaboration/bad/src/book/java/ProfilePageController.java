import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/profiles")
public class ProfilePageController {
    private final UserProfileRepository m_userProfileRepository;
    private final ThirdPartyHtmlSanitizer m_htmlSanitizer;

    public ProfilePageController(
            UserProfileRepository userProfileRepository,
            ThirdPartyHtmlSanitizer htmlSanitizer
    ) {
        this.m_userProfileRepository = userProfileRepository;
        this.m_htmlSanitizer = htmlSanitizer;
    }

    @GetMapping(value = "/{userId}",
                                  produces = MediaType.TEXT_HTML_VALUE)
    public String renderProfilePage(@PathVariable UserId userId) {
        UserProfile profile = m_userProfileRepository.load(userId);

        String displayNameHtml = m_htmlSanitizer.sanitize(
            profile.richDisplayName().exposeUnchecked()
        );

        return "<!doctype html>"
                + "<html>"
                + "<head><title>Profile</title></head>"
                + "<body>"
                + "<h1>" + displayNameHtml + "</h1>"
                + "</body>"
                + "</html>";
    }
}
