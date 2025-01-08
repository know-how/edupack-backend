package com.edupack.security;

import lombok.val;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.stream.Stream;

@Configuration
public class CorsOriginConfiguration {

    @Bean
    public CorsFilter corsFilter() {
        val source = new UrlBasedCorsConfigurationSource();
        val config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOrigin("**");
        config.addAllowedOriginPattern("*");
        config.addAllowedHeader("*");
        Stream.of(HttpMethod.values()).forEach(config::addAllowedMethod);
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);


//        val source = new UrlBasedCorsConfigurationSource();
//        val config = new CorsConfiguration();
//        config.setAllowCredentials(true);
//        config.addAllowedOrigin("*");
//        config.addAllowedOriginPattern("*");
//        config.addAllowedHeader("*");
//        Stream.of(HttpMethod.values()).forEach(config::addAllowedMethod);
//        source.registerCorsConfiguration("/**", config);
//        return new CorsFilter(source);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:4200")
                        .allowedOrigins("http://localhost:8181")
                        .allowedMethods("*")
                        .maxAge(3600L)
                        .allowedHeaders("*")
                        .exposedHeaders("Authorization")
                        .allowedHeaders("*");
//                registry.addMapping("/**");
            }
        };
    }

}
