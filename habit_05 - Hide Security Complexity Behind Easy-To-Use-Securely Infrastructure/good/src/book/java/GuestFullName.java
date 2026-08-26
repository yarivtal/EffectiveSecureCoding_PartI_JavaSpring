public final class GuestFullName extends Pii<String> {
    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 40;

    public static GuestFullName valueOf(String raw) {
        return new GuestFullName(raw);
    }

    public GuestFullName(String value) {
        super(validate(value));
    }

    private static String validate(String value) {
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Invalid guest full name.");
        }

        int wordCount = 0;
        boolean insideWord = false;

        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);

            if (Character.isLetter(current)) {
                if (!insideWord) {
                    wordCount++;
                    insideWord = true;
                }

                continue;
            }

            if (current == ' ') {
                if (!insideWord || index == value.length() - 1) {
                    throw new IllegalArgumentException("Invalid guest full name.");
                }

                insideWord = false;
                continue;
            }

            boolean isInternalNamePunctuation =
                    (current == '\'' || current == '-')
                    && index > 0
                    && index < value.length() - 1
                    && Character.isLetter(value.charAt(index - 1))
                    && Character.isLetter(value.charAt(index + 1));

            if (!isInternalNamePunctuation) {
                throw new IllegalArgumentException("Invalid guest full name.");
            }
        }

        if (wordCount < 2) {
            throw new IllegalArgumentException("Invalid guest full name.");
        }
        return value;
    }
}
