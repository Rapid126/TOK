package com.example.system_zarzadzania_wydarzeniami.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Konfiguracja zabezpieczeń aplikacji.
 */
@Configuration
public class SecurityConfig {

    /**
     * Definiuje łańcuch filtrów bezpieczeństwa dla aplikacji.
     *
     * @param http obiekt konfiguracji HttpSecurity używany do dostosowania zabezpieczeń
     * @return zbudowany łańcuch filtrów bezpieczeństwa
     * @throws Exception w przypadku problemów podczas konfiguracji HttpSecurity
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll() // pozwól na wszystko
                )
                .csrf(csrf -> csrf.disable())
                .formLogin(login -> login.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
