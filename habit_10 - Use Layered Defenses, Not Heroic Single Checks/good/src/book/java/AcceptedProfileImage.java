import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import org.apache.tika.Tika;
import org.springframework.web.multipart.MultipartFile;

public class AcceptedProfileImage {
    private static final int MIN_SIZE_BYTES = 1;
    private static final int MAX_SIZE_BYTES = 2 * 1024 * 1024;
    private static final Tika TIKA = new Tika();

    private static final Map<String, String> EXTENSION_TO_MEDIA_TYPE =
        Map.of(
            "png", "image/png",
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg"
        );

    private final String m_detectedMediaType;
    private final byte[] m_bytes;

    public static AcceptedProfileImage from(
            MultipartFile file
    ) throws IOException {
        UploadContext uploadContext = new UploadContext(
            file.getOriginalFilename(), file.getContentType()
        );
        Optional<String> extension =
            extensionOf(uploadContext.originalFilename());

        uploadContext
        .throwIfTrue(file.getSize() < MIN_SIZE_BYTES,
                     UploadRejectionReason.EMPTY_FILE)
        .throwIfTrue(file.getSize() > MAX_SIZE_BYTES,
                     UploadRejectionReason.FILE_TOO_LARGE)
        .throwIfTrue(extension.isEmpty(),
                     UploadRejectionReason.MISSING_EXTENSION)
        .throwIfTrue(
            !EXTENSION_TO_MEDIA_TYPE.containsKey(extension.get()),
            UploadRejectionReason.ILLEGAL_EXTENSION)
        .throwIfTrue(
            !EXTENSION_TO_MEDIA_TYPE.get(extension.get())
                .equals(uploadContext.declaredContentType()),
            UploadRejectionReason.EXTENSION_MISMATCH);

        return new AcceptedProfileImage(
            file.getBytes(),
            tikaDetectedMediaType -> uploadContext
                .assignDetectedMediaType(tikaDetectedMediaType)
                .throwIfTrue(
                    !EXTENSION_TO_MEDIA_TYPE
                        .containsValue(tikaDetectedMediaType),
                    UploadRejectionReason.ILLEGAL_BINARY_FORMAT)
                .throwIfTrue(
                    !uploadContext.declaredContentType()
                        .equals(tikaDetectedMediaType),
                    UploadRejectionReason.BINARY_FORMAT_MISMATCH)
        );
    }

    private AcceptedProfileImage(
            byte[] bytes,
            Consumer<String> detectedMediaTypeAcceptOrThrow
    ) {
        String detectedMediaType = detectMediaType(bytes);

        detectedMediaTypeAcceptOrThrow.accept(detectedMediaType);

        this.m_detectedMediaType = detectedMediaType;
        this.m_bytes = bytes;
    }

    public String detectedMediaType() {
        return m_detectedMediaType;
    }

    public int sizeBytes() {
        return m_bytes.length;
    }

    public void writeTo(OutputStream output) throws IOException {
        output.write(m_bytes);
    }

    private static Optional<String> extensionOf(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex < 0 || lastDotIndex == filename.length() - 1) {
            return Optional.empty();
        }

        return Optional.of(
            filename.substring(lastDotIndex + 1).toLowerCase(Locale.ROOT)
        );
    }

    private static String detectMediaType(byte[] bytes) {
        return TIKA.detect(bytes);
    }
}
