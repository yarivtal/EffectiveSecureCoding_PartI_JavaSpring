import java.io.IOException;
import java.util.List;
import org.springframework.http.CacheControl;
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
public class AdminController {
    private static final long MAX_IMPORT_SIZE_BYTES = 5 * 1024 * 1024;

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
    public ResponseEntity<List<ReportSummary>> listReports() {
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(m_reportService.listReports());
    }

    @GetMapping("/reports/{reportId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ReportDetails getReport(@PathVariable ReportId reportId) {
        // BUG: the route forgot overriding the 24-hour cache policy.
        return m_reportService.getReport(reportId);
    }

    @PostMapping("/reports/import")
    public ResponseEntity<Void> importReports(
            @RequestParam MultipartFile file
    ) throws IOException {
        if (file.getSize() > MAX_IMPORT_SIZE_BYTES) {
            return ResponseEntity.badRequest().build();
        }

        m_importService.importReports(file.getInputStream());

        // BUG: this route forgot the authorization check.
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore()).build();
    }
}
