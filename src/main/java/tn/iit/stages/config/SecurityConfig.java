package tn.iit.stages.config;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.http.HttpStatus;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfig {
    // Le principal contient l'identifiant stable ; la connexion utilise l'e-mail.
    public static final String USERS_BY_EMAIL =
            "select id, password, activated from users where email = lower(trim(?))";
    public static final String AUTHORITIES_BY_ID =
            "select id, role from users where id = ?";


    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Autowired
    public void globalConfig(
            AuthenticationManagerBuilder auth,
            DataSource dataSource,
            PasswordEncoder encoder) throws Exception {

        auth.jdbcAuthentication()
                .dataSource(dataSource)
                .usersByUsernameQuery(USERS_BY_EMAIL)
                .authoritiesByUsernameQuery(AUTHORITIES_BY_ID)
                .rolePrefix("ROLE_")
                .passwordEncoder(encoder);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(regles -> regles
                .requestMatchers("/login", "/css/**").permitAll()
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/enseignant/**", "/api/enseignant/**").hasRole("ENSEIGNANT")
                .requestMatchers("/etudiant/**", "/api/etudiant/**").hasRole("ETUDIANT")
                .anyRequest().authenticated())
            // Une session expirée sur l’API renvoie 401 ; les pages SSR gardent leur redirection.
            .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, exception) -> {
                if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED).commence(request, response, exception);
                } else {
                    new LoginUrlAuthenticationEntryPoint("/login").commence(request, response, exception);
                }
            }))
            .formLogin(login -> login
                .loginPage("/login")
                .usernameParameter("email")
                .defaultSuccessUrl("/", true)
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login")
                .permitAll());

        return http.build();
    }
}