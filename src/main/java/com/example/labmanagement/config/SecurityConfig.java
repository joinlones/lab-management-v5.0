package com.example.labmanagement.config;

import com.example.labmanagement.repo.UserRepo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final UserRepo userRepo;

    public SecurityConfig(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**","/js/**","/images/**","/webjars/**").permitAll()

                        // Projects: просмотр — любой залогиненный, изменения — ADMIN/LEAD
                        .requestMatchers(HttpMethod.GET,  "/projects/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/projects/*/assign").hasAnyRole("ADMIN","LEAD")
                        .requestMatchers(HttpMethod.POST, "/projects/*/participants/*/remove").hasAnyRole("ADMIN","LEAD")
                        .requestMatchers(HttpMethod.POST, "/projects/**").hasAnyRole("ADMIN","LEAD")

                        // Employees — только ADMIN
                        .requestMatchers("/employees/**").hasRole("ADMIN")

                        // Experiments — пример: RESEARCHER (под себя можешь расширить)
                        .requestMatchers("/experiments/**").hasRole("RESEARCHER")

                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(l -> l.logoutUrl("/logout").logoutSuccessUrl("/login?logout").permitAll())

                // Для демо отключено. Если включишь CSRF — не забудь скрытые токены в формах.
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepo.findByUsername(username)
                .map(u -> org.springframework.security.core.userdetails.User
                        .withUsername(u.getUsername())
                        .password(u.getPassword())
                        .roles(u.getRole().name())
                        .disabled(!u.isEnabled())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Для локальной отладки ок (пароли в БД в открытом виде).
        return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
    }
}
