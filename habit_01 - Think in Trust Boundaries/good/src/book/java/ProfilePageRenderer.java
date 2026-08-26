import org.springframework.stereotype.Service;
import static j2html.TagCreator.body;
import static j2html.TagCreator.h1;
import static j2html.TagCreator.html;
import static j2html.TagCreator.text;

@Service
public final class ProfilePageRenderer {
    private final UserRepository m_userRepository;

    public ProfilePageRenderer(UserRepository userRepository) {
        this.m_userRepository = userRepository;
    }

    public String renderProfilePage(long userId) {
        UserProfile profile = m_userRepository.loadProfile(userId);

        return html(
            body(
                h1(
                    text("Welcome, "),
                    text(profile.displayName().toString())
                )
            )
        ).render();
    }
}
