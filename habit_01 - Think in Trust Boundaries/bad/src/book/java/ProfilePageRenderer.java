import org.springframework.stereotype.Service;

@Service
public final class ProfilePageRenderer {
    private final UserRepository m_userRepository;

    public ProfilePageRenderer(UserRepository userRepository) {
        this.m_userRepository = userRepository;
    }

    public String renderProfilePage(long userId) {
        UserProfile profile = m_userRepository.loadProfile(userId);

        return "<html>"
                + "<body>"
                + "<h1>Welcome, " + profile.displayName() + "</h1>"
                + "</body>"
                + "</html>";
    }
}
