import java.util.UUID;

public record FileId(UUID value) {
    public static FileId valueOf(String raw) {
        return new FileId(UUID.fromString(raw));
    }
}
