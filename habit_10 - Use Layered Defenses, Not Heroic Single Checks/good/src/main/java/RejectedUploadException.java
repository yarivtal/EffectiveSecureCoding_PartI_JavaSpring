import java.util.Optional;

public final class RejectedUploadException extends RuntimeException {
    private final UploadRejectionReason m_reason;
    private final String m_originalFilename;
    private final String m_declaredContentType;
    private final Optional<String> m_detectedMediaType;

    public RejectedUploadException(
            UploadRejectionReason reason,
            String originalFilename,
            String declaredContentType,
            Optional<String> detectedMediaType
    ) {
        super("Rejected profile image upload.");
        this.m_reason = reason;
        this.m_originalFilename = originalFilename;
        this.m_declaredContentType = declaredContentType;
        this.m_detectedMediaType = detectedMediaType;
    }

    public UploadRejectionReason reason() {
        return m_reason;
    }

    public String originalFilename() {
        return m_originalFilename;
    }

    public String declaredContentType() {
        return m_declaredContentType;
    }

    public Optional<String> detectedMediaType() {
        return m_detectedMediaType;
    }
}
