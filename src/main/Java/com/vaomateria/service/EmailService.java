package com.vaomateria.service;

import com.vaomateria.model.Feedback;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

/** Envia notificações somente se todos os dados SMTP forem configurados no ambiente. */
public class EmailService {
    private final String host = System.getenv("EMAIL_SMTP_HOST");
    private final String port = System.getenv("EMAIL_SMTP_PORT");
    private final String username = System.getenv("EMAIL_USERNAME");
    private final String password = System.getenv("EMAIL_PASSWORD");
    private final String recipient = System.getenv("EMAIL_TO_NOTIFY");

    public void sendNewFeedbackNotification(Feedback feedback) {
        if (blank(host) || blank(port) || blank(username) || blank(password) || blank(recipient)) {
            System.out.println("Notificação por e-mail desativada: configure as variáveis SMTP para habilitá-la.");
            return;
        }
        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.ssl.enable", "true");
        Session session = Session.getInstance(properties, new Authenticator() {
            @Override protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient, false));
            message.setSubject("Vão & Matéria Arquitetura — nova mensagem recebida", "UTF-8");
            message.setText("Uma nova mensagem foi enviada pelo formulário do site.\n\n" +
                    "Nome: " + feedback.getNome() + "\n" +
                    "E-mail: " + feedback.getEmail() + "\n" +
                    "Mensagem: " + feedback.getMensagem() + "\n" +
                    "Data: " + feedback.getDataEnvio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), "UTF-8");
            Transport.send(message);
        } catch (MessagingException ex) {
            System.err.println("Não foi possível enviar notificação por e-mail: " + ex.getMessage());
        }
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
}
