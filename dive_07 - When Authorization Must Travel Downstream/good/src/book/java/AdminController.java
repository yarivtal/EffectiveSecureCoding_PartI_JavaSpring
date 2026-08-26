import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@PreAuthorize("denyAll()")
public class AdminController {
    private final ReportService m_reportService;
    private final ReportAccessAuthorizer m_reportAccessAuthorizer;

    public AdminController(
            ReportService reportService,
            ReportAccessAuthorizer reportAccessAuthorizer
    ) {
        this.m_reportService = reportService;
        this.m_reportAccessAuthorizer = reportAccessAuthorizer;
    }

    @GetMapping("/reports")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ReportSummary> listReports(
            Authentication authentication
    ) {
        AuthorizedReportAccess access =
            m_reportAccessAuthorizer.requireAccess(authentication);

        return m_reportService.listReports(access);
    }

    @GetMapping("/reports/{reportId}")
    @PreAuthorize(
        "hasRole('ADMIN') && "
            + "@reportAccess.canView(authentication, #reportId)"
    )
    public ReportDetails getReport(
            @PathVariable ReportId reportId,
            Authentication authentication
    ) {
        AuthorizedReportAccess access =
            m_reportAccessAuthorizer.requireAccess(authentication);

        return m_reportService.getReport(reportId, access);
    }
}
