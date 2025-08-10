# Email Notification Templates

This directory contains email notification templates used by the notification-service module.

## Template Overview

These HTML templates use Thymeleaf templating engine to render dynamic content in email notifications.

### Available Templates

1. **welcome-email.html** - Sent to new users when they register
2. **password-reset.html** - Sent when a user requests a password reset
3. **notification-alert.html** - Generic template for various notification types
4. **account-verification.html** - Sent to verify a user's email address

## Configuration

Templates are configured in `email-templates.xml` which defines:
- Template metadata (name, description, subject)
- Required and optional parameters
- Delivery configuration
- Default settings

The XML schema definition is in `email-templates.xsd`.

## Usage

These templates are used by the `NotificationTemplateEngineImpl` service which processes the templates and replaces placeholders with dynamic content.

### Required Parameters

Each template has specific required parameters that must be provided when sending:

- **welcome-email.html**:
  - `userName` - The recipient's name
  - `loginUrl` - URL to the login page
  - `currentYear` - Current year for copyright

- **password-reset.html**:
  - `userName` - The recipient's name
  - `resetUrl` - URL with reset token
  - `expiryHours` - Hours until the reset link expires
  - `currentYear` - Current year for copyright

- **notification-alert.html**:
  - `userName` - The recipient's name
  - `notificationTitle` - Title of the notification
  - `notificationMessage` - Message content
  - `notificationPriority` - Priority level (HIGH, MEDIUM, LOW)
  - `notificationCenterUrl` - URL to notification center
  - `currentYear` - Current year for copyright

- **account-verification.html**:
  - `userName` - The recipient's name
  - `verificationUrl` - URL with verification token
  - `verificationCode` - Alternative verification code
  - `expiryHours` - Hours until the verification link expires
  - `currentYear` - Current year for copyright

## Development Guidelines

When updating or creating templates:

1. Maintain consistent styling with other templates
2. Test with various email clients
3. Add required parameters to the XML configuration
4. Update this README when adding new templates

## TODO

- Add localization support for multi-language templates
- Create mobile-responsive designs for all templates
- Implement AMP email support for interactive templates

## FIXME

- Improve security by adding client IP address to password reset emails
- Implement resend verification functionality