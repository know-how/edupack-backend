package com.edupack.security;

import com.edupack.security.jwt.JwtAuthenticationEntryPoint;
import com.edupack.security.jwt.JwtRequestFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableWebSecurity
@Configuration
@EnableWebMvc
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    private final UserDetailsService jwtUserDetailsService;

    private final JwtRequestFilter jwtRequestFilter;

    public WebSecurityConfig(JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
                             UserDetailsService jwtUserDetailsService,
                             JwtRequestFilter jwtRequestFilter) {
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.jwtUserDetailsService = jwtUserDetailsService;
        this.jwtRequestFilter = jwtRequestFilter;
    }

//    @Autowired
//    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
//        auth.userDetailsService(jwtUserDetailsService).passwordEncoder(passwordEncoder());
//        auth.inMemoryAuthentication().withUser("admin").password("%$Password123").roles("ADMIN");
//    }

    @Override
    public void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(jwtUserDetailsService).passwordEncoder(passwordEncoder());
        auth.inMemoryAuthentication().withUser("admin").password("%$Password123").roles("ADMIN");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    public void configure(WebSecurity web) {
        web.ignoring().antMatchers(HttpMethod.OPTIONS, "/**");
        web.ignoring().antMatchers("/v2/com.edupack.projects.api-docs", "/configuration/**",
                "/swagger-resources/**", "/swagger-ui.html", "/webjars/**", "/com.edupack.projects.api-docs/**");
    }

    @Override
    protected void configure(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.csrf().disable()
                .authorizeRequests()
                .antMatchers("/authenticate").permitAll()
//                .antMatchers("/v1/pesepay/payments/transactions/**").permitAll()
//                .antMatchers("/v1/product-payment").permitAll()
                .antMatchers("/v1/users/forgot-password").permitAll()
                .antMatchers("/v1/users/reset-password").permitAll()
                .antMatchers("/v1/admission").permitAll()
                .antMatchers("/v1/hr/department").permitAll()
//                .antMatchers("/v1/hr/department/all-department").permitAll()
                .antMatchers("/v1/hr/employee)").permitAll()
//                .antMatchers("/v1/products/required-fields").permitAll()
//                .antMatchers("/v1/currencies/all").permitAll()
//                .antMatchers("/v1/query-customer-details").permitAll()
//                .antMatchers("/v1/zesa-transactions/by-reference").permitAll()
//                .antMatchers("/v1/products/{productId}/required-fields").permitAll()
//                .antMatchers("/v1/bundle-plan-types/all").permitAll()
//                .antMatchers("/v1/bundle-plan-types/all-active").permitAll()
//                .antMatchers("/v1/bundle-plan-types/{planId}/data-bundle-types/active").permitAll()
//                .antMatchers("/v1/airtime-transactions/by-reference").permitAll()
//                .antMatchers("/v1/netone-transactions/by-reference").permitAll()
//                .antMatchers("/v1/sms-charges/by-currency-code").permitAll()
//                .antMatchers("/v1/tuition-payment").permitAll()
//                .antMatchers("/v1/institutions/all").permitAll()
//                .antMatchers("/v1/donation-receiver-create-account").permitAll()
//                .antMatchers("/v1/donation-receiver-account").permitAll()
//                .antMatchers("/v1/donation-receiver-account/all").permitAll()
//                .antMatchers("/v1/donation-receiver-account-update/{receiverId}").permitAll()
//                .antMatchers("/v1/donation-receiver-account/{receiverId}").permitAll()
//                .antMatchers("/v1/institutions/{institutionId}/institution-fee-types").permitAll()
//                .antMatchers("/v1/institutions/{institutionId}").permitAll()
                .antMatchers("/swagger-ui.html", "/swagger-resources/**", "/v2/com.edupack.projects.api-docs/**", "/v2/com.edupack.projects.api-docs").permitAll();
//                .anyRequest()
//                .authenticated();
//                .and()
//                .exceptionHandling()
//                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
//                .and()
//                .sessionManagement()
//                .sessionCreationPolicy(SessionCreationPolicy.STATELESS);

        httpSecurity.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

    }
}