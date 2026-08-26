import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public final class UploadExceptionHandler {
    @ExceptionHandler(RejectedUploadException.class)
    public ResponseEntity<Void> handleRejectedUpload(
            RejectedUploadException exception,
            Authentication authentication
    ) {
        AuthenticatedUser user =
            (AuthenticatedUser) authentication.getPrincipal();
        UploadSecurityLogger.rejectedProfileImage(user, exception);
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(MissingUploadMetadataException.class)
    public ResponseEntity<Void> handleMissingUploadMetadata(
            MissingUploadMetadataException exception,
            Authentication authentication
    ) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        UploadSecurityLogger.rejectedProfileImage(user, exception);
        return ResponseEntity.badRequest().build();
    }
}
