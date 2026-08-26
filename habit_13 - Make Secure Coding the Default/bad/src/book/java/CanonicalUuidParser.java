import java.util.UUID;

public final class CanonicalUuidParser {
    private static final int CANONICAL_UUID_LENGTH = 36;

    public static UUID parse(String raw, String what) {
        String errorMessage = "Invalid " + what + ".";

        if (raw.length() != CANONICAL_UUID_LENGTH
                || raw.charAt(8) != '-'
                || raw.charAt(13) != '-'
                || raw.charAt(18) != '-'
                || raw.charAt(23) != '-') {
            throw new IllegalArgumentException(errorMessage);
        }

        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(errorMessage, ex);
        }
    }
}
