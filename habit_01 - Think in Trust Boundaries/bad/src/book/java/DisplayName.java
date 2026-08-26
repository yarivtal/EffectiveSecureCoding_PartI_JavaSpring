import java.util.regex.Pattern;

public final class DisplayName {
    private static final Pattern DISPLAY_NAME_PATTERN =
        Pattern.compile("^[A-Za-z][A-Za-z0-9 .'-]{1,39}$");

    private final String m_value;

    public DisplayName(String value) {
        this.m_value = validate(value);
    }

    private static String validate(String value) {
        if (!DISPLAY_NAME_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid display name.");
        }
        return value;
    }

    @Override
    public String toString() {
        return m_value;
    }
}
