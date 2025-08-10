package com.gradlemedium200.productcatalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for the product catalog module.
 * 
 * This class serves as the entry point for the Product Catalog application.
 * It configures and bootstraps the Spring Boot application context, enabling
 * auto-configuration and component scanning for the product catalog module.
 * 
 * @author gradlemedium200
 * @version 1.0
 */
@SpringBootApplication
public class ProductCatalogApplication {

    /**
     * Main method that serves as the entry point for the application.
     * 
     * This method launches the Spring Boot application, initializing the
     * application context and starting embedded servers.
     * 
     * @param args command line arguments passed to the application
     */
    public static void main(String[] args) {
        // Launch the Spring Boot application with the provided arguments
        SpringApplication.run(ProductCatalogApplication.class, args);
        
        // TODO: Add application-specific startup logging
        
        // FIXME: Configure graceful shutdown hooks if needed
    }
    
    // The application relies on Spring Boot's auto-configuration to set up
    // necessary beans and services based on classpath dependencies.
    // Additional configuration can be added to ProductCatalogConfig class
    // for application-specific customizations.
}