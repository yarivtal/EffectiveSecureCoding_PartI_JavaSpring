import java.net.http.HttpTimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public final class ApiExceptionHandler {
    private static final Logger LOGGER =
        LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ChatThreadNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMissingThread(
            ChatThreadNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("Chat thread not found."));
    }

    @ExceptionHandler(HttpTimeoutException.class)
    public ResponseEntity<ErrorResponse> handleAiTimeout(
            HttpTimeoutException exception
    ) {
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
            .body(new ErrorResponse("Summary request timed out."));
    }

    @ExceptionHandler(EmptyChatThreadException.class)
    public ResponseEntity<ErrorResponse> handleEmptyThread(
            EmptyChatThreadException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(new ErrorResponse("An empty chat thread cannot be summarized."));
    }

    @ExceptionHandler(AiServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleAiUnavailable(
            AiServiceUnavailableException exception
    ) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(new ErrorResponse("The summary service is temporarily unavailable."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(
            Exception exception
    ) {
        LOGGER.atError()
            .setCause(exception)
            .log("unhandled_api_exception");

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("Unexpected server error."));
    }
}
