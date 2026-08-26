import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InvoiceArchiveWebConfiguration implements WebMvcConfigurer
{
    private static final String INVOICE_ARCHIVE_ROOT =
        "/srv/saas/invoices/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/invoices/**")
                .addResourceLocations("file:" + INVOICE_ARCHIVE_ROOT);
    }
}
