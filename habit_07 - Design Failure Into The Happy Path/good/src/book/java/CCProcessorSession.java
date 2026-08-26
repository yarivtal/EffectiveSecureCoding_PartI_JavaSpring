public final class CCProcessorSession {
    private final CCProcessorSessionId m_id;
    private final CCProcessorSessionData m_sessionData;

    public CCProcessorSession(
            CCProcessorSessionId id,
            CCProcessorSessionData sessionData
    ) {
        this.m_id = id;
        this.m_sessionData = sessionData;
    }

    public CCProcessorSessionId id() {
        return m_id;
    }

    public CCProcessorSessionData sessionData() {
        return m_sessionData;
    }
}
