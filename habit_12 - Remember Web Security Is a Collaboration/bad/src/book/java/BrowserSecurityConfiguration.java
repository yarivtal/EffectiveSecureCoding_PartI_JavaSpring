import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class BrowserSecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
                                                     throws Exception {
        return http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/profiles/**").authenticated()
                .anyRequest().denyAll()
            )
            .formLogin(withDefaults())
            .build();
    }
}
