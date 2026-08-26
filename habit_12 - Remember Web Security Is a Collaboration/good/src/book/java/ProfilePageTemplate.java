import org.springframework.stereotype.Component;

@Component
public class ProfilePageTemplate {
    public String render(ProfileHtmlSanitizer.SanitizedHtml displayNameHtml) {
        return HtmlPage.create()
                .title("Profile")
                .externalScript("/js/profile-page.js")
                .headingHtml(displayNameHtml)
                .render();
    }
}
