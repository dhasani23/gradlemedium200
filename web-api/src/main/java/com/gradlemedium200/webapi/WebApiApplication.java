package com.gradlemedium200.webapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.ComponentScan;

/**
 * Main Spring Boot application class that bootstraps the web API module and configures the application.
 * This class initializes the application context and configures Spring components.
 * 
 * @author GradleMedium200 Team
 * @version 1.0
 */
@SpringBootApplication
@ComponentScan({
    "com.gradlemedium200.webapi",
    "com.gradlemedium200.core",
    "com.gradlemedium200.usermanagement",
    "com.gradlemedium200.productcatalog",
    "com.gradlemedium200.ordermanagement",
    "com.gradlemedium200.payment",
    "com.gradlemedium200.notification"
})
public class WebApiApplication {

    // Logger for the application
    private static final Logger logger = LoggerFactory.getLogger(WebApiApplication.class);
    
    /**
     * Main method to start the application.
     * Initializes Spring Boot application context and starts embedded server.
     *
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        logger.info("Starting Web API Application...");
        
        try {
            SpringApplication.run(WebApiApplication.class, args);
            logger.info("Web API Application started successfully");
        } catch (Exception e) {
            logger.error("Failed to start Web API Application", e);
            // FIXME: Implement proper error handling and graceful shutdown
            System.exit(1);
        }
    }
}