import java.util.EnumSet;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("reportAccess")
public final class ReportAccessAuthorizer {
    private final ReportRepository m_reportRepository;

    public ReportAccessAuthorizer(ReportRepository reportRepository) {
        this.m_reportRepository = reportRepository;
    }

    public AuthorizedReportAccess requireAccess(
            Authentication authentication
    ) {
        if (!hasAuthority(authentication, "ROLE_ADMIN")) {
            throw new AccessDeniedException("Administrator access required.");
        }

        Set<ReportType> allowedTypes =
            EnumSet.of(ReportType.OPERATIONAL);

        if (hasAuthority(authentication, "FINANCIAL_ACCESS")) {
            allowedTypes.add(ReportType.FINANCIAL);
        }

        return new AuthorizedReportAccess(allowedTypes);
    }

    public boolean canView(
            Authentication authentication,
            ReportId reportId
    ) {
        try {
            AuthorizedReportAccess access =
                requireAccess(authentication);

            return m_reportRepository.findTypeById(reportId)
                .map(access::allows)
                .orElse(false);
        } catch (AccessDeniedException exception) {
            return false;
        }
    }

    private boolean hasAuthority(
            Authentication authentication,
            String requiredAuthority
    ) {
        return authentication.getAuthorities().stream()
            .anyMatch(authority ->
                requiredAuthority.equals(authority.getAuthority())
            );
    }
}
