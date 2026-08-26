public abstract class Pii<TValue> {
    private final TValue m_value;

    protected Pii(TValue value) {
        this.m_value = value;
    }

    public TValue exposeUnchecked() {
        return m_value;
    }

    @Override
    public String toString() {
        return "[PII]";
    }
}
