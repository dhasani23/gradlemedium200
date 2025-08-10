package com.gradlemedium200.webapi.filter;

import org.springframework.web.filter.OncePerRequestFilter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Filter for handling Cross-Origin Resource Sharing (CORS) to allow requests from specified origins.
 * This filter adds appropriate CORS headers to the response based on configuration.
 */
public class CorsFilter extends OncePerRequestFilter {

    /**
     * List of allowed origins for CORS requests
     */
    private List<String> allowedOrigins;

    /**
     * List of allowed HTTP methods
     */
    private List<String> allowedMethods;

    /**
     * List of allowed HTTP headers
     */
    private List<String> allowedHeaders;

    /**
     * List of headers to expose to the client
     */
    private List<String> exposedHeaders;

    /**
     * Max age of CORS preflight response cache in seconds
     */
    private long maxAge;

    /**
     * Default constructor with sensible defaults for CORS configuration
     */
    public CorsFilter() {
        this.allowedOrigins = new ArrayList<>();
        this.allowedMethods = Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS");
        this.allowedHeaders = Arrays.asList("Origin", "Content-Type", "Accept", "Authorization", "X-Requested-With");
        this.exposedHeaders = Arrays.asList("Content-Disposition");
        this.maxAge = 3600L; // 1 hour
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
            FilterChain filterChain) throws ServletException, IOException {
        
        String origin = request.getHeader("Origin");

        // Add CORS headers only if origin is present
        if (origin != null) {
            // Check if the origin is allowed
            if (isOriginAllowed(origin)) {
                response.setHeader("Access-Control-Allow-Origin", origin);
                response.setHeader("Access-Control-Allow-Credentials", "true");
            } else {
                // TODO: Consider logging denied origin attempts for security monitoring
            }

            // For preflight requests (OPTIONS method)
            if ("OPTIONS".equals(request.getMethod())) {
                // Set allowed methods
                if (allowedMethods != null && !allowedMethods.isEmpty()) {
                    response.setHeader("Access-Control-Allow-Methods", 
                            String.join(", ", allowedMethods));
                }

                // Set allowed headers
                if (allowedHeaders != null && !allowedHeaders.isEmpty()) {
                    response.setHeader("Access-Control-Allow-Headers", 
                            String.join(", ", allowedHeaders));
                }

                // Set max age
                if (maxAge > 0) {
                    response.setHeader("Access-Control-Max-Age", String.valueOf(maxAge));
                }

                // FIXME: Some browsers might require an empty response body for preflight requests
                // We might need to return here without forwarding to the filter chain
                return;
            }

            // Add exposed headers for non-preflight requests
            if (exposedHeaders != null && !exposedHeaders.isEmpty()) {
                response.setHeader("Access-Control-Expose-Headers", 
                        String.join(", ", exposedHeaders));
            }
        }

        try {
            // Continue with the filter chain
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            // FIXME: Improve error handling to provide better diagnostics
            logger.error("Error occurred during filter processing", e);
            throw e;
        }
    }

    /**
     * Check if the provided origin is allowed based on the configured allowed origins
     *
     * @param origin Origin to check
     * @return true if origin is allowed, false otherwise
     */
    private boolean isOriginAllowed(String origin) {
        // If no allowed origins are configured, deny all
        if (allowedOrigins == null || allowedOrigins.isEmpty()) {
            return false;
        }

        // If "*" is in the allowed origins, all origins are allowed
        if (allowedOrigins.contains("*")) {
            return true;
        }

        // Check if the origin matches any of the allowed origins
        for (String allowedOrigin : allowedOrigins) {
            // Exact match
            if (allowedOrigin.equals(origin)) {
                return true;
            }
            
            // Handle wildcard subdomains (e.g., *.example.com)
            if (allowedOrigin.startsWith("*.")) {
                String domain = allowedOrigin.substring(2); // Remove "*."
                if (origin.endsWith(domain) && origin.charAt(origin.length() - domain.length() - 1) == '.') {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Set the list of allowed origins
     *
     * @param allowedOrigins List of allowed origins
     */
    public void setAllowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    /**
     * Set the list of allowed HTTP methods
     *
     * @param allowedMethods List of allowed HTTP methods
     */
    public void setAllowedMethods(List<String> allowedMethods) {
        this.allowedMethods = allowedMethods;
    }

    /**
     * Set the list of allowed HTTP headers
     *
     * @param allowedHeaders List of allowed HTTP headers
     */
    public void setAllowedHeaders(List<String> allowedHeaders) {
        this.allowedHeaders = allowedHeaders;
    }

    /**
     * Set the list of headers to expose to the client
     *
     * @param exposedHeaders List of headers to expose
     */
    public void setExposedHeaders(List<String> exposedHeaders) {
        this.exposedHeaders = exposedHeaders;
    }

    /**
     * Set the max age of CORS preflight response cache in seconds
     *
     * @param maxAge Max age in seconds
     */
    public void setMaxAge(long maxAge) {
        this.maxAge = maxAge;
    }
}