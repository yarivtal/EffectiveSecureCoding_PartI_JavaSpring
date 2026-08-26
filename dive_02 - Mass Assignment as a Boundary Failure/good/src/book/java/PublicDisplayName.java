import com.fasterxml.jackson.annotation.JsonCreator;

public final class PublicDisplayName {
    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 60;

    private final String m_value;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public PublicDisplayName(String raw) {
        this.m_value = validate(raw);
    }

    public static PublicDisplayName valueOf(String raw) {
        return new PublicDisplayName(raw);
    }

    private static String validate(String raw) {
        if (raw.isBlank()) {
            throw new IllegalArgumentException("Public display name is required.");
        }

        if (raw.length() < MIN_LENGTH) {
            throw new IllegalArgumentException("Public display name is too short.");
        }

        if (raw.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Public display name is too long.");
        }

        for (int i = 0; i < raw.length(); ) {
            int codePoint = raw.codePointAt(i);

            if (ProfileTextValidation.isProblematicUnicode(codePoint)) {
                throw new IllegalArgumentException("Public display name contains unsupported characters.");
            }

            i += Character.charCount(codePoint);
        }

        return raw;
    }

    public String exposeUnchecked() {
        return m_value;
    }

    @Override
    public String toString() {
        return m_value;
    }
}
