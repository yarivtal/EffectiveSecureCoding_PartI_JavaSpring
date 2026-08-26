import java.util.UUID;

public record ProfileImageId(UUID value) {
    public static ProfileImageId create() {
        return new ProfileImageId(UUID.randomUUID());
    }

    public String storageName() {
        return value + ".img"; // internal, neutral, storage suffix
    }
}
