package com.example.customers.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@TestConfiguration
@EnableWebSecurity
public class TestSecurityConfig {

    static {
        System.out.println("[TestSecurityConfig] Инициализация тестовой конфигурации безопасности");
    }

    @Bean
    public SecurityFilterChain testFilterChain(HttpSecurity http) throws Exception {
        System.out.println("[TestSecurityConfig] Создание SecurityFilterChain для тестов");
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            .httpBasic(httpBasic -> {});
        System.out.println("[TestSecurityConfig] CSRF отключен, аутентификация включена");
        return http.build();
    }
}
