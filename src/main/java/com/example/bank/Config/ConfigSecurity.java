package com.example.bank.Config;

import com.example.bank.Service.MyUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@EnableWebSecurity
@Configuration
@RequiredArgsConstructor
public class ConfigSecurity {

    private final MyUserDetailsService myUserDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(myUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authenticationProvider(daoAuthenticationProvider())
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/api/v1/customer/register").permitAll()

                        .requestMatchers(
                                "/api/v1/employee/register",
                                "/api/v1/employee/all",
                                "/api/v1/account/all",
                                "/api/v1/account/activate/**",
                                "/api/v1/account/block/**"
                        ).hasAuthority("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/v1/customer/**")
                        .hasAnyAuthority("ADMIN", "EMPLOYEE")

                        // CUSTOMER only
                        .requestMatchers(
                                "/api/v1/account/create/**",
                                "/api/v1/account/my-accounts",
                                "/api/v1/account/details/**",
                                "/api/v1/account/deposit/**",
                                "/api/v1/account/withdraw/**",
                                "/api/v1/account/transfer/**",
                                "/api/v1/account/update/**",
                                "/api/v1/account/delete/**",
                                "/api/v1/customer/update",
                                "/api/v1/customer/delete"
                        ).hasAuthority("CUSTOMER")

                        .requestMatchers(
                                "/api/v1/employee/update",
                                "/api/v1/employee/delete"
                        ).hasAuthority("EMPLOYEE")

                        .anyRequest().authenticated()
                )

                .logout(logout -> logout
                        .logoutUrl("/api/v1/auth/logout")
                        .deleteCookies("JSESSIONID")
                        .invalidateHttpSession(true))

                .httpBasic(httpBasic -> {});

        return http.build();
    }
}
