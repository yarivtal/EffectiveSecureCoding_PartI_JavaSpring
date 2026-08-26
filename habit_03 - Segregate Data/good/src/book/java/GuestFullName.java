public final class GuestFullName extends Pii<String> {
    public static GuestFullName valueOf(String raw) {
        return new GuestFullName(raw);
    }

    public GuestFullName(String value) {
        super(validate(value));
    }

    private static String validate(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Guest full name is required.");
        }

        if (value.length() < 3) {
            throw new IllegalArgumentException("Guest full name is too short.");
        }

        if (value.length() > 100) {
            throw new IllegalArgumentException("Guest full name is too long.");
        }

        for (int i = 0; i < value.length(); i++) {
            if (Character.isISOControl(value.charAt(i))) {
                throw new IllegalArgumentException("Guest full name contains illegal control characters.");
            }
        }

        return value;
    }
}
