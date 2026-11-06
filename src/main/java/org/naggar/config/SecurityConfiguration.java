package org.naggar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/sign-in", "/WEB-INF/views/**", "/css/**", "/js/**").permitAll()
                        .requestMatchers("/approvals", "/audit").hasRole("SUPERVISOR")
                        .requestMatchers("/api/auth/me").authenticated()
                        .requestMatchers("/", "/dashboard", "/copilot", "/knowledge").authenticated()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/sign-in")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/sign-in?logout")
                        .permitAll());

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        var employee = User.withUsername("employee")
                .password(passwordEncoder.encode("Employee@123"))
                .roles("EMPLOYEE")
                .build();
        var supervisor = User.withUsername("supervisor")
                .password(passwordEncoder.encode("Supervisor@123"))
                .roles("SUPERVISOR")
                .build();

        return new InMemoryUserDetailsManager(employee, supervisor);
    }
}
