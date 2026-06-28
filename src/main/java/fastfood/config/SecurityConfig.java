package fastfood.config;

import fastfood.security.AuditLogoutHandler;
import fastfood.security.LegacyPasswordEncoder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DefaultAuthenticationEventPublisher;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Substitui LoginDialog.java + SessionManager.java do desktop.
 *
 * - Login por formulário (equivalente ao LoginDialog).
 * - Sessão HTTP guarda o utilizador autenticado (equivalente ao SessionManager,
 *   que era estático e global na app desktop — aqui cada sessão de browser
 *   tem o seu próprio utilizador, o que é mais correto para multi-utilizador).
 * - Perfil "admin" tem acesso a funcionários e relatórios; "operador" só
 *   acede a produtos e pedidos (dashboard).
 *
 * Não declaramos um DaoAuthenticationProvider manual: como só existe um
 * UserDetailsService (FuncionarioUserDetailsService) e um PasswordEncoder
 * (LegacyPasswordEncoder) como beans, o Spring Security 6 monta o
 * provider automaticamente a partir deles.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new LegacyPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public AuthenticationEventPublisher authenticationEventPublisher(ApplicationEventPublisher publisher) {
        return new DefaultAuthenticationEventPublisher(publisher);
    }

    /** Necessário para que .maximumSessions() detete corretamente sessões expiradas/encerradas. */
    @Bean
    public org.springframework.security.web.session.HttpSessionEventPublisher httpSessionEventPublisher() {
        return new org.springframework.security.web.session.HttpSessionEventPublisher();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, ApiKeyFilter apiKeyFilter,
                                            AuditLogoutHandler auditLogoutHandler) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**", "/ws/**").permitAll()
                .requestMatchers("/funcionarios/**", "/relatorios/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?erro")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .addLogoutHandler(auditLogoutHandler)
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(1)
            )
            // O endpoint TCP equivalente (POST /api/pedidos) é chamado por
            // terminais remotos sem sessão de browser — protegido por API key
            // em vez de CSRF (ver ApiKeyFilter).
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/ws/**"))
            .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
