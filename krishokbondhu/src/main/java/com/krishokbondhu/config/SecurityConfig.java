package com.krishokbondhu.config;

import com.krishokbondhu.service.AppUserDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** কে কোন পেজে ঢুকতে পারবে, আর লগইন/লগআউট কীভাবে কাজ করবে তা এখানে ঠিক করা হয়। */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** পাসওয়ার্ড কখনো সরাসরি রাখা হয় না, BCrypt দিয়ে হ্যাশ করে রাখা হয়। */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           AppUserDetailsService userDetailsService,
                                           @Value("${app.remember-key:change-this-secret-key}") String rememberKey) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/error",
                        "/style.css", "/app.js", "/chat.js", "/uploads/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/market").permitAll()
                .requestMatchers("/crops", "/crops/**").hasRole("FARMER")
                .requestMatchers(HttpMethod.POST, "/orders", "/orders/*/cancel").hasRole("BUYER")
                .requestMatchers(HttpMethod.POST, "/orders/*/accept", "/orders/*/reject", "/orders/*/complete").hasRole("FARMER")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("phone")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll())
            .rememberMe(r -> r
                .key(rememberKey)
                .rememberMeParameter("remember")
                .tokenValiditySeconds(60 * 60 * 24 * 30)
                .userDetailsService(userDetailsService))
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .deleteCookies("remember-me")
                .permitAll());
        return http.build();
    }
}
