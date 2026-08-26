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
        String text = String.valueOf(m_value);

        if (text.length() <= 4) {
            return "****";
        }

        return text.substring(0, 2) + "****"
             + text.substring(text.length() - 2);
    }
}
