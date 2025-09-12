package com.edupack.security;

import com.edupack.security.jwt.JwtUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.security
 * @DATE : 06/24/2025
 */
@Configuration
// REMOVED: @RequiredArgsConstructor
public class ApplicationConfig {

    // REMOVED: The constructor and the final field. The class now has no state.

    /**
     * This bean has NO dependencies, so Spring can create it very early.
     * It will now be available for any service that needs it, like UserPasswordService.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /**
     * The JwtUserDetailsService dependency is now injected directly into the method
     * that needs it. Spring handles this automatically.
     */
    @Bean
    public AuthenticationProvider authenticationProvider(JwtUserDetailsService userDetailsService) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        // We can call the other @Bean method directly. Spring manages the proxy.
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
