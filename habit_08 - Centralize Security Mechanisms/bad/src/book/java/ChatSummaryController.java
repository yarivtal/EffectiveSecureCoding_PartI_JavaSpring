import java.net.http.HttpTimeoutException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat/threads")
public class ChatSummaryController {
    private final ChatSummaryService m_chatSummaryService;

    public ChatSummaryController(ChatSummaryService chatSummaryService) {
        this.m_chatSummaryService = chatSummaryService;
    }

    @PostMapping("/{threadId}/summary")
    @PreAuthorize(
        "@chatThreadAccess.canSummarize(authentication, #threadId)"
    )
    public ResponseEntity<?> summarizeThread(
            @PathVariable ChatThreadId threadId
    ) {
        try {
            return ResponseEntity.ok(
                m_chatSummaryService.summarize(threadId)
            );
        } catch (ChatThreadNotFoundException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("Chat thread not found."));
        } catch (EmptyChatThreadException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(
                    "An empty chat thread cannot be summarized."
                ));
        } catch (AiServiceUnavailableException exception) {
            return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse(exception.getMessage()));
        } catch (HttpTimeoutException exception) {
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                .body(new ErrorResponse("Summary request timed out."));
        } catch (Exception exception) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Unexpected server error."));
        }
    }
}
