import java.util.List;
import org.springframework.stereotype.Service;

@Service
public final class ReportService {
    private final ReportRepository m_reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.m_reportRepository = reportRepository;
    }

    public List<ReportSummary> listReports(
            AuthorizedReportAccess access
    ) {
        return m_reportRepository.findVisibleReports(access);
    }

    // original service getReport version - access grant checks are NOT carried into the service
    // for a single report.
    // a real production system should just ONE of these getReport() methods.
    public ReportDetails getReport(ReportId reportId) {
        return m_reportRepository.findReport(reportId); // no repository-level access grant checks
    }

    // getReport demonstrating that for a sensitive operation, the authorization scope can
    // travel into the service as a redundant defense.
    // a real production system should just ONE of these getReport() methods.
    public ReportDetails getReport(
            ReportId reportId,
            AuthorizedReportAccess access
    ) {
        return m_reportRepository.findReport(reportId, access); // repository double-checks access grants
    }
}
