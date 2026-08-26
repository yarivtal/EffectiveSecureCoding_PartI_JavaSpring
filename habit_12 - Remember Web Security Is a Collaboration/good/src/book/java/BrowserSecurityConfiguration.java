import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
public class BrowserSecurityConfiguration {
    private static final String CONTENT_SECURITY_POLICY =
        String.join("; ",
            "default-src 'self'", "script-src 'self'",
            "style-src 'self'", "img-src 'self'",
            "connect-src 'self'", "object-src 'none'",
            "base-uri 'self'", "form-action 'self'",
            "frame-ancestors 'none'",
            "require-trusted-types-for 'script'",
            "trusted-types profileDisplayName"
        );

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
                                                     throws Exception {
        return http
        .requiresChannel(c -> c.anyRequest().requiresSecure())
        .csrf(withDefaults())
        .headers(headers -> headers
            .contentSecurityPolicy(
                csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY)
            )
            .httpStrictTransportSecurity(hsts -> hsts
                .includeSubDomains(true) // domain wide commitment
                .preload(true)           // domain wide commitment
                .maxAgeInSeconds(31536000)
            )
            .frameOptions(frame -> frame.deny())
            .referrerPolicy(referrer -> referrer.policy(
                ReferrerPolicyHeaderWriter
                .ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN
            ))
            .contentTypeOptions(withDefaults())
        )
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/profiles/**")
                .authenticated().anyRequest().denyAll()
        )
        .formLogin(withDefaults())
        .build();
    }
}
