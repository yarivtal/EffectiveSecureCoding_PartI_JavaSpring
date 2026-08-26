import java.util.Set;

public final class AuthorizedReportAccess {
    private final Set<ReportType> m_allowedReportTypes;

    AuthorizedReportAccess(Set<ReportType> allowedReportTypes) {
        this.m_allowedReportTypes = Set.copyOf(allowedReportTypes);
    }

    public boolean allows(ReportType reportType) {
        return m_allowedReportTypes.contains(reportType);
    }
}
