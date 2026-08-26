import com.fasterxml.jackson.annotation.JsonCreator;

public final class ProfileBio extends Pii<String> {
    private static final int MAX_LENGTH = 500;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public ProfileBio(String raw) {
        super(validate(raw));
    }

    public static ProfileBio valueOf(String raw) {
        return new ProfileBio(raw);
    }

    private static String validate(String raw) {
        String normalized = raw.replace("\r\n", "\n")
            .replace('\r', '\n');

        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Profile bio is too long.");
        }

        for (int i = 0; i < normalized.length(); ) {
            int codePoint = normalized.codePointAt(i);

            if (isForbiddenInProfileBio(codePoint)) {
                throw new IllegalArgumentException("Profile bio contains unsupported characters.");
            }

            i += Character.charCount(codePoint);
        }

        return normalized;
    }

    private static boolean isForbiddenInProfileBio(int codePoint) {
        if (codePoint == '\n') {
            return false;
        }

        return ProfileTextValidation.isProblematicUnicode(codePoint);
    }
}
