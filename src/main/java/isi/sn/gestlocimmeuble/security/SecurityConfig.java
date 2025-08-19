package isi.sn.gestlocimmeuble.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider();
        p.setUserDetailsService(userDetailsService);
        p.setPasswordEncoder(passwordEncoder());
        return p;
    }

    @Bean
    SecurityFilterChain appChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(a -> a
                        // Public
                        .requestMatchers("/", "/offres/**", "/locataires/register", "/login",
                                "/css/**","/js/**","/images/**","/webjars/**","/h2-console/**")
                        .permitAll()
                        // Locataire
                        .requestMatchers("/mes-demandes/**","/demandes/**","/mes-contrats/**","/mes-paiements/**")
                        .hasRole("LOCATAIRE")
                        // Admin / gestion / proprio
                        .requestMatchers("/contrats/**","/immeubles/**","/unites/**","/paiements/**","/admin/**")
                        .hasAnyRole("ADMIN","PROPRIETAIRE")
                        // Le reste
                        .anyRequest().authenticated()
                )
                .formLogin(l -> l
                        .loginPage("/login").permitAll()
                        // Revient à la page demandée si protégée ; sinon /offres
                        .defaultSuccessUrl("/offres", false)
                )
                .logout(l -> l.logoutUrl("/logout").permitAll())
                .csrf(c -> c.ignoringRequestMatchers("/h2-console/**"))
                .headers(h -> h.frameOptions(f -> f.disable()));
        return http.build();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
