import java.net.http.HttpTimeoutException;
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
    public ChatThreadSummary summarizeThread(
            @PathVariable ChatThreadId threadId
    ) throws HttpTimeoutException {
        return m_chatSummaryService.summarize(threadId);
    }
}
