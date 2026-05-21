package com.detask.util;

import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.mail.*;
import javax.mail.internet.*;

/**
 * Sends notification emails via SMTP.
 * Configure SMTP_HOST, SMTP_USER, SMTP_PASS for your mail server.
 * If not configured, logs the email content instead.
 */
public class EmailService {

    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());

    // Configure these for real email sending
    private static final String SMTP_HOST = System.getProperty("detask.smtp.host", "");
    private static final String SMTP_PORT = System.getProperty("detask.smtp.port", "587");
    private static final String SMTP_USER = System.getProperty("detask.smtp.user", "");
    private static final String SMTP_PASS = System.getProperty("detask.smtp.pass", "");

    private EmailService() {}

    public static void sendInvitation(String toEmail, String teamName, String password) {
        String subject = "Приглашение в команду DeTask: " + teamName;
        String body = "Здравствуйте!\n\n"
                + "Вас пригласили в команду «" + teamName + "» в системе управления проектами DeTask.\n\n"
                + "Данные для входа:\n"
                + "  Название команды: " + teamName + "\n"
                + "  Почта: " + toEmail + "\n"
                + "  Пароль: " + password + "\n\n"
                + "Для входа запустите приложение DeTask и нажмите «Подключиться к команде».\n\n"
                + "С уважением,\nКоманда DeTask";
        sendEmail(toEmail, subject, body);
    }

    public static void sendRegistrationConfirmation(String toEmail, String teamName) {
        String subject = "Команда «" + teamName + "» успешно создана в DeTask";
        String body = "Здравствуйте!\n\n"
                + "Ваша команда «" + teamName + "» успешно зарегистрирована в системе управления проектами DeTask.\n\n"
                + "Почта владельца: " + toEmail + "\n\n"
                + "С уважением,\nКоманда DeTask";
        sendEmail(toEmail, subject, body);
    }

    private static void sendEmail(String to, String subject, String body) {
        if (SMTP_HOST.isEmpty() || SMTP_USER.isEmpty()) {
            // No SMTP configured — just log
            LOGGER.info("=== EMAIL (not sent — SMTP not configured) ===");
            LOGGER.info("To: " + to);
            LOGGER.info("Subject: " + subject);
            LOGGER.info("Body:\n" + body);
            LOGGER.info("==============================================");
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SMTP_USER, SMTP_PASS);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SMTP_USER, "DeTask"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
            LOGGER.info("Email sent to " + to);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to send email to " + to, e);
        }
    }
}
