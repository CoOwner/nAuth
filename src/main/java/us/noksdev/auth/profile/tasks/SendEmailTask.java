package us.noksdev.auth.profile.tasks;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import us.noksdev.auth.nAuth;
import us.noksdev.auth.profile.Profile;

import java.io.UnsupportedEncodingException;
import java.util.Properties;

public class SendEmailTask implements Runnable {

    private static nAuth main = nAuth.getInstance();

    private static final String HOST = main.getConfigFile().getString("SMTP.HOST");
    private static final String USERNAME = main.getConfigFile().getString("SMTP.USER");
    private static final String PASSWORD = main.getConfigFile().getString("SMTP.PASSWORD");

    private String email;
    private String link;
    private Profile profile;

    public SendEmailTask(String email, String link, Profile profile) {
        this.email = email;
        this.link = link;
        this.profile = profile;
    }

    @Override
    public void run() {
        Properties props = new Properties();
        props.put("mail.smtp.host", HOST);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.socketFactory.port", "465");
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.port", "465");

        Session session = Session.getDefaultInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(USERNAME, PASSWORD);
                    }
                });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(USERNAME, "SanePvP Network"));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
            message.setSubject("Registration - Confirmation");
            message.setText("Thank you for registering! In order to complete your registration you must verify your email.\n" +
                    "Please click on the following link to finish the registration process:\nhttps://sanepvp.com/confirm/" + link + "\n\n" +
                    "Thanks,\n" +
                    "SanePvP Network Team");

            Transport.send(message);
            profile.save();
        } catch (MessagingException | UnsupportedEncodingException e) {
        	e.printStackTrace();
        }
    }
}
