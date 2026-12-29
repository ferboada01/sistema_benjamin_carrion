package ec.edu.benjamincarrion.identity.configuration;

import ec.edu.benjamincarrion.identity.infrastructure.security.MustChangePasswordFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain applicationSecurity(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/login", "/actuator/health", "/styles.css", "/images/**").permitAll()
                        .requestMatchers("/admin/account/password").authenticated()
                        .requestMatchers(HttpMethod.GET, "/admin/students/new").hasAuthority("students.create")
                        .requestMatchers(HttpMethod.POST, "/admin/students").hasAuthority("students.create")
                        .requestMatchers(HttpMethod.POST, "/admin/students/*/archive").hasAuthority("students.archive")
                        .requestMatchers(HttpMethod.POST, "/admin/students/*/restore").hasAuthority("students.restore")
                        .requestMatchers(HttpMethod.POST, "/admin/students/*").hasAuthority("students.update")
                        .requestMatchers(HttpMethod.GET, "/admin/students/*/edit").hasAuthority("students.update")
                        .requestMatchers(HttpMethod.GET, "/admin/students", "/admin/students/**").hasAuthority("students.read")
                        .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/actuator/**").denyAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/admin", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID"))
                .addFilterAfter(new MustChangePasswordFilter(), AuthorizationFilter.class)
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
