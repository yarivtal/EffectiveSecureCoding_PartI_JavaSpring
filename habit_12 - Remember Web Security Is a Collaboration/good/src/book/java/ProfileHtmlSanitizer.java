import org.springframework.stereotype.Component;

@Component
public class ProfileHtmlSanitizer {
    private final ThirdPartyHtmlSanitizer m_htmlSanitizer;

    public ProfileHtmlSanitizer(ThirdPartyHtmlSanitizer htmlSanitizer) {
        this.m_htmlSanitizer = htmlSanitizer;
    }

    public static final class SanitizedHtml {
        private final String m_value;

        private SanitizedHtml(String value) { // note "private" access
            m_value = value;
        }
    }

    public SanitizedHtml sanitizeDisplayName(RichDisplayName name) {
        String sanitizedHtml = m_htmlSanitizer.sanitize(
                                               name.exposeUnchecked());

        return new SanitizedHtml(sanitizedHtml);
    }
}
