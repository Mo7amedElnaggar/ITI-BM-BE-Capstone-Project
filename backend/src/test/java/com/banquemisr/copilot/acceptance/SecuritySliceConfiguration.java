package com.banquemisr.copilot.acceptance;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

/**
 * The MVC test slice does not import Spring Security's auto-configuration, which is where the
 * {@code HttpSecurity} builder comes from. Enabling web security here makes the production
 * {@code SecurityConfig} filter chain usable in a test without a database.
 */
@Configuration
@EnableWebSecurity
class SecuritySliceConfiguration {
}
