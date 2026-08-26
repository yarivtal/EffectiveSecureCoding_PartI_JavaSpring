import java.util.Objects;

public record UpdateProfileRequest(
        PublicDisplayName publicDisplayName,
        ProfileBio bio
) {
    public UpdateProfileRequest {
        Objects.requireNonNull(publicDisplayName, "Public display name is required.");
        Objects.requireNonNull(bio, "Profile bio is required.");
    }
}
