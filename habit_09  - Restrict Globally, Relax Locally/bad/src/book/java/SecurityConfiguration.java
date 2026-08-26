import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {
        return http
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/", "/health", "/login").permitAll()
                .anyRequest().authenticated()
            )
            .headers(headers -> headers
                .cacheControl(cacheControl -> cacheControl.disable())
                .addHeaderWriter(new DefaultCacheHeadersWriter())
            )
            .build();
    }
}
