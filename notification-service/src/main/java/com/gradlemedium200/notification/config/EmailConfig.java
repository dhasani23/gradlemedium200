package com.gradlemedium200.notification.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.thymeleaf.spring5.SpringTemplateEngine;  // Changed from spring4 to spring5
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.templateresolver.ITemplateResolver;

import java.util.Properties;

/**
 * Configuration class for email notification service.
 * Provides beans and properties required for sending emails and processing email templates.
 */
@Configuration
public class EmailConfig {

    // SMTP server configuration properties
    @Value("${notification.email.smtp.host}")
    private String smtpHost;

    @Value("${notification.email.smtp.port}")
    private Integer smtpPort;

    @Value("${notification.email.smtp.username}")
    private String username;

    @Value("${notification.email.smtp.password}")
    private String password;

    @Value("${notification.email.from}")
    private String fromAddress;

    @Value("${notification.email.reply-to}")
    private String replyToAddress;

    @Value("${notification.email.ssl.enabled}")
    private boolean sslEnabled;

    @Value("${notification.email.connection.timeout:30000}")
    private Integer connectionTimeout;

    /**
     * Creates and configures the JavaMailSender bean for sending emails.
     * 
     * @return Configured JavaMailSender instance
     */
    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        
        // Configure basic connection settings
        mailSender.setHost(smtpHost);
        mailSender.setPort(smtpPort);
        mailSender.setUsername(username);
        mailSender.setPassword(password);
        
        // Configure mail properties
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", sslEnabled);
        props.put("mail.debug", "false"); // Change to true for debugging
        props.put("mail.smtp.connectiontimeout", connectionTimeout);
        props.put("mail.smtp.timeout", connectionTimeout);
        
        // FIXME: Add additional properties for handling connection failures and retry logic
        
        return mailSender;
    }

    /**
     * Creates a template resolver for email templates.
     * 
     * @return Configured template resolver
     */
    private ITemplateResolver emailTemplateResolver() {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/email-templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode("HTML");
        templateResolver.setCharacterEncoding("UTF-8");
        templateResolver.setCacheable(true);
        
        // TODO: Implement template caching strategy for production environments
        
        return templateResolver;
    }

    /**
     * Creates and configures the SpringTemplateEngine for processing email templates.
     * 
     * @return Configured SpringTemplateEngine instance
     */
    @Bean
    public SpringTemplateEngine emailTemplateEngine() {
        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.addTemplateResolver(emailTemplateResolver());
        
        // Additional dialect registration can be added here if needed
        // templateEngine.addDialect(new LayoutDialect());
        
        return templateEngine;
    }
    
    /**
     * Get the configured from address for email notifications
     * 
     * @return Email from address
     */
    public String getFromAddress() {
        return fromAddress;
    }
    
    /**
     * Get the configured reply-to address for email notifications
     * 
     * @return Email reply-to address
     */
    public String getReplyToAddress() {
        return replyToAddress;
    }
}