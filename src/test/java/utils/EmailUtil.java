package utils;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class EmailUtil {

    public static void sendEmail(String traceId, String filePath) throws Exception {

        final String from = ConfigReader.getProperty("emailFrom");
        final String password = ConfigReader.getProperty("emailPassword");
        final String To = ConfigReader.getProperty("emailTo");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(from, password);
                    }
                });
        //Enable Debug Logging
        session.setDebug(true);

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(To));
        message.setSubject("🚨 Automation Failure Alert");

        // Body
        MimeBodyPart body = new MimeBodyPart();
        body.setText("Test Failed\nTraceID: " + traceId);

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(body);

        MimeBodyPart attachment = new MimeBodyPart();
        attachment.attachFile(filePath);
        multipart.addBodyPart(attachment);

        message.setContent(multipart);

        System.out.println("Sending email...");
        Transport.send(message);
        System.out.println("Email Sent Successfully!");
    }
}