import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.CacheControlHeadersWriter;

@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
                                                     throws Exception {
        return http
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers("/", "/health", "/login").permitAll()
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .anyRequest().denyAll()
        )
        .headers(headers -> headers
            // Remove and re-register the default policy, for visibility
            .cacheControl(cacheControl -> cacheControl.disable())
            .addHeaderWriter(new CacheControlHeadersWriter())
                .contentSecurityPolicy(csp -> csp.policyDirectives(

                    "default-src 'self'; object-src 'none'; "
                        + "frame-ancestors 'none'"

                ))
            )
            .build();
    }
}
