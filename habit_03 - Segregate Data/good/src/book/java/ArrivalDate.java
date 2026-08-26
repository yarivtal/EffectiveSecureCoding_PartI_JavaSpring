import java.time.LocalDate;

public final class ArrivalDate {
    private static final LocalDate MIN_ACCEPTED_DATE = LocalDate.of(1980, 1, 1);

    private final LocalDate m_value;

    public static ArrivalDate valueOf(String raw) {
        return new ArrivalDate(LocalDate.parse(raw));
    }

    public ArrivalDate(LocalDate value) {
        this.m_value = validate(value);
    }

    public LocalDate exposeUnchecked() {
        return m_value;
    }

    @Override
    public String toString() {
        return m_value.toString();
    }

    private static LocalDate validate(LocalDate value) {
        LocalDate today = LocalDate.now();

        if (value.isBefore(MIN_ACCEPTED_DATE)) {
            throw new IllegalArgumentException("Arrival date is too early.");
        }

        if (value.isAfter(today)) {
            throw new IllegalArgumentException("Arrival date cannot be in the future.");
        }

        return value;
    }
}
