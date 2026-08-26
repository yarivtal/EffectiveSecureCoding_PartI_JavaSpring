import java.util.Objects;

public abstract class Pii<TValue> {
    private final TValue m_value;

    protected Pii(TValue value) {
        this.m_value = Objects.requireNonNull(value);
    }

    public final TValue exposeUnsecured() {
        return m_value;
    }

    @Override
    public final String toString() {
        return "*****";
    }
}
