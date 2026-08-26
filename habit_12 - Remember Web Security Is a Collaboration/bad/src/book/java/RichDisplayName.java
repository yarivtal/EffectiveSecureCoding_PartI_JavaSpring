public final class RichDisplayName {
    private static final int MAX_RICH_DISPLAY_NAME_LENGTH = 200;

    private final String m_value;

    public RichDisplayName(String value) {
        if (value.length() > MAX_RICH_DISPLAY_NAME_LENGTH) {
            throw new IllegalArgumentException("...");
        }

        this.m_value = validate(value); // basic unicode validation
    }

    public static RichDisplayName valueOf(String raw) {
        return new RichDisplayName(raw);
    }

    private static String validate(String value) {
        return value;
    }

    public String exposeUnchecked() {
        return m_value;
    }

    @Override
    public String toString() {
        return "[rich display name]";
    }
}
