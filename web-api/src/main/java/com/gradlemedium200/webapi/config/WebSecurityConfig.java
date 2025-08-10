package com.gradlemedium200.webapi.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.gradlemedium200.webapi.security.JwtAuthenticationFilter;
import com.gradlemedium200.webapi.security.JwtTokenProvider;
import com.gradlemedium200.usermanagement.service.UserService;

/**
 * Security configuration for the web API.
 * Handles authentication and authorization for API endpoints.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;
    
    /**
     * Constructor with JWT token provider and user service.
     * 
     * @param jwtTokenProvider JWT token provider for token operations
     * @param userService User service for user data access
     */
    @Autowired
    public WebSecurityConfig(JwtTokenProvider jwtTokenProvider, UserService userService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userService = userService;
    }
    
    /**
     * Configure HTTP security.
     * Defines which URL paths should be secured and which should be ignored.
     * 
     * @param http HttpSecurity instance to be configured
     * @throws Exception if configuration fails
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // @formatter:off
        http
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                // Public endpoints
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/api/public/**").permitAll()
                // Swagger UI endpoints
                .antMatchers("/swagger-ui.html", "/swagger-resources/**", "/v2/api-docs", "/webjars/**").permitAll()
                // Health check endpoints
                .antMatchers("/actuator/health", "/health").permitAll()
                // Secured endpoints
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers("/api/user/**").hasRole("USER")
                // All other requests need to be authenticated
                .anyRequest().authenticated()
            .and()
            .exceptionHandling()
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(403);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Access denied\", \"message\": \"" + 
                                              accessDeniedException.getMessage() + "\"}");
                })
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"" + 
                                              authException.getMessage() + "\"}");
                });
        // @formatter:on
            
        // Add JWT filter before the standard authentication filter
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        
        // FIXME: Consider adding CORS configuration based on environment
        // TODO: Add rate limiting for API endpoints to prevent abuse
    }
    
    /**
     * Configure authentication manager.
     * 
     * @param auth AuthenticationManagerBuilder to use
     * @throws Exception if configuration fails
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(username -> userService.loadUserByUsername(username))
            .passwordEncoder(passwordEncoder());
    }

    /**
     * Expose authentication manager bean.
     * 
     * @return AuthenticationManager bean
     * @throws Exception if bean creation fails
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    /**
     * Configure password encoder.
     * Using BCrypt for secure password hashing.
     * 
     * @return PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Using BCrypt with default strength (10)
        // TODO: Consider adjusting strength based on security requirements
        return new BCryptPasswordEncoder();
    }

    /**
     * Create JWT authentication filter bean.
     * This filter processes JWT tokens for authentication.
     * 
     * @return JwtAuthenticationFilter instance
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtTokenProvider, userService);
    }
}