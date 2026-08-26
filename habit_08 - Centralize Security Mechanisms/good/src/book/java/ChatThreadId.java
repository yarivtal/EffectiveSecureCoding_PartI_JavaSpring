import java.util.UUID;

public record ChatThreadId(UUID value) {
    public static ChatThreadId valueOf(String raw) {
        return new ChatThreadId(UUID.fromString(raw));
    }
}
