import java.time.Duration;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.header.HeaderWriter;

public final class DefaultCacheHeadersWriter implements HeaderWriter {
    private static final String DEFAULT_CACHE_POLICY =
        CacheControl.maxAge(Duration.ofHours(24))
            .cachePrivate()
            .getHeaderValue();

    @Override
    public void writeHeaders(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        if (hasCachePolicy(response) ||
            response.getStatus() == HttpStatus.NOT_MODIFIED.value()
        ) {
            return;
        }

        response.setHeader(
            HttpHeaders.CACHE_CONTROL,
            DEFAULT_CACHE_POLICY
        );
    }

    private boolean hasCachePolicy(HttpServletResponse response) {
        return response.getHeader(HttpHeaders.CACHE_CONTROL) != null
            || response.getHeader(HttpHeaders.PRAGMA) != null
            || response.getHeader(HttpHeaders.EXPIRES) != null;
    }
}
