import java.io.IOException;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin")
@PreAuthorize("denyAll()")
public class AdminController {
    private final ReportService m_reportService;
    private final ImportService m_importService;

    public AdminController(
            ReportService reportService,
            ImportService importService
    ) {
        this.m_reportService = reportService;
        this.m_importService = importService;
    }

    @GetMapping("/reports")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ReportSummary> listReports() {
        return m_reportService.listReports();
    }

    @GetMapping("/reports/{reportId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ReportDetails getReport(@PathVariable ReportId reportId) {
        return m_reportService.getReport(reportId);
    }

    @PostMapping("/reports/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> importReports(
            @RequestParam MultipartFile file
    ) throws IOException {
        m_importService.importReports(file.getInputStream());
        return ResponseEntity.ok().build();
    }
}
