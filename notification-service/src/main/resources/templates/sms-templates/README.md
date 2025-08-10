# SMS Templates Directory

This directory contains XML templates used by the notification service for sending SMS messages.

## Template Structure

Each template is defined in an XML file with the following structure:

```xml
<sms-template>
    <name>template-name</name>
    <description>Template description</description>
    <version>1.0</version>
    <content>Template content with ${placeholders}</content>
    <placeholders>
        <placeholder name="placeholderName" required="true|false" description="Description"/>
    </placeholders>
    <metadata>
        <priority>LOW|MEDIUM|HIGH</priority>
        <category>CATEGORY_NAME</category>
        <max-length>160</max-length>
    </metadata>
</sms-template>
```

## Available Templates

- **welcome-notification.xml**: Sent to new users after registration
- **password-reset.xml**: Contains verification code for password reset requests
- **order-confirmation.xml**: Sent after successful order placement
- **delivery-notification.xml**: Sent when an order is out for delivery
- **payment-reminder.xml**: Reminder for upcoming or overdue payments

## Usage Guidelines

1. SMS templates should be kept under 160 characters when possible to avoid message splitting
2. Use placeholders consistently across templates
3. Ensure all required placeholders are documented
4. Use clear and concise language appropriate for SMS messaging

## Implementation Notes

- Templates are processed using the Velocity template engine
- Placeholders are marked with ${placeholderName} syntax
- Template loading is handled by `NotificationTemplateEngineImpl`
- SMS delivery is managed by `SmsNotificationChannel`

## TODO

- Add templates for:
  - Payment confirmation
  - Shipping delay notification
  - Appointment reminders
  - Back-in-stock notifications

---

For more information, refer to the notification service documentation.