import java.util.Optional;
import org.springframework.util.StringUtils;

public final class UploadContext {
    private final String m_originalFilename;
    private final String m_declaredContentType;
    private Optional<String> m_detectedMediaType;

    public UploadContext(
            String originalFilename,
            String declaredContentType
    ) {
        if (!StringUtils.hasText(originalFilename)
            || !StringUtils.hasText(declaredContentType)
        ) {
            throw new MissingUploadMetadataException();
        }

        this.m_originalFilename = originalFilename;
        this.m_declaredContentType = declaredContentType;
        this.m_detectedMediaType = Optional.empty();
    }

    public String originalFilename() {
        return m_originalFilename;
    }

    public String declaredContentType() {
        return m_declaredContentType;
    }

    public UploadContext assignDetectedMediaType(String detectedMediaType) {
        if (!StringUtils.hasText(detectedMediaType)) {
            throw new MissingUploadMetadataException();
        }

        this.m_detectedMediaType = Optional.of(detectedMediaType);
        return this;
    }

    public UploadContext throwIfTrue(
            boolean condition,
            UploadRejectionReason reason
    ) {
        if (condition) {
            throw new RejectedUploadException(
                reason,
                m_originalFilename,
                m_declaredContentType,
                m_detectedMediaType
            );
        }
        return this;
    }
}
