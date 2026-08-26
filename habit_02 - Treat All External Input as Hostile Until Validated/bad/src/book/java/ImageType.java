import java.util.Locale;
import java.util.Set;

public enum ImageType {
    PNG("image/png", Set.of("png")),
    JPEG("image/jpeg", Set.of("jpg", "jpeg")),
    WEBP("image/webp", Set.of("webp"));

    private final String m_contentType;
    private final Set<String> m_extensions;

    ImageType(String contentType, Set<String> extensions) {
        this.m_contentType = contentType;
        this.m_extensions = extensions;
    }

    public String contentType() {
        return m_contentType;
    }

    public boolean acceptsExtension(String extension) {
        return m_extensions.contains(extension.toLowerCase(Locale.ROOT));
    }
}
