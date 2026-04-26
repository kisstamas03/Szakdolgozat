package com.melearning.elearning.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    private String getTemplate(String firstName, String contentHtml) {
        return """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:0 auto;">
              <div style="background:#0D1321;padding:24px;text-align:center;border-radius:12px 12px 0 0;">
                <h1 style="color:#fff;margin:0;font-size:22px;">🎓 ME-Learning</h1>
              </div>
              <div style="background:#fff;padding:32px;border:1px solid #E5E9F2;">
                <h2 style="color:#111827;">Szia, %s!</h2>
                %s
              </div>
              <div style="background:#F8FAFF;padding:16px;text-align:center;
                          border-radius:0 0 12px 12px;border:1px solid #E5E9F2;border-top:none;">
                <p style="color:#9CA3AF;font-size:12px;margin:0;">
                  © 2024 ME-Learning – me.learning.admin@gmail.com
                </p>
              </div>
            </div>
            """.formatted(firstName, contentHtml);
    }

    public void sendRegistrationEmail(String toEmail, String firstName) {
        String content = """
            <p style="color:#4B5563;line-height:1.6;">
              Sikeresen regisztráltál a ME-Learning platformra. Mostantól elérheted az összes kurzust.
            </p>
            <div style="text-align:center;margin:28px 0;">
              <a href="%s/courses" style="background:#3B6FE8;color:#fff;padding:14px 28px;border-radius:10px;text-decoration:none;font-weight:700;">Kurzusok böngészése →</a>
            </div>
            """.formatted(baseUrl);
        sendHtmlEmail(toEmail, "Üdvözlünk a ME-Learningen!", getTemplate(firstName, content));
    }

    public void sendPasswordChangeEmail(String toEmail, String firstName) {
        String content = """
            <div style="background:#FFFBEB;border:1px solid #FDE68A;padding:16px;border-radius:10px;">
              <p style="color:#92400E;margin:0;font-weight:600;">⚠️ Jelszavad megváltozott.</p>
            </div>
            <p style="color:#4B5563;margin-top:15px;">Ha nem te módosítottad, azonnal vedd fel velünk a kapcsolatot.</p>
            """;
        sendHtmlEmail(toEmail, "Jelszóváltoztatás értesítő", getTemplate(firstName, content));
    }

    public void sendUsernameChangeEmail(String toEmail, String firstName, String newUsername) {
        String content = """
            <div style="background:#F0F9FF;border:1px solid #BAE6FD;padding:16px;border-radius:10px;">
              <p style="color:#0369A1;margin:0;font-weight:600;">ℹ️ Felhasználóneved megváltozott.</p>
              <p style="margin:8px 0 0; color:#0c4a6e;">Az új felhasználóneved: <strong>%s</strong></p>
            </div>
            """.formatted(newUsername);
        sendHtmlEmail(toEmail, "Felhasználónév módosítva", getTemplate(firstName, content));
    }

    public void sendEmailChangeEmail(String toEmail, String firstName) {
        String content = """
            <div style="background:#F0FDF4;border:1px solid #BBF7D0;padding:16px;border-radius:10px;">
              <p style="color:#15803D;margin:0;font-weight:600;">📧 Email címed sikeresen módosítva.</p>
            </div>
            <p style="color:#4B5563;margin-top:15px;">Mostantól erre a címre fogod kapni az értesítéseket.</p>
            """;
        sendHtmlEmail(toEmail, "Email cím módosítva", getTemplate(firstName, content));
    }

    public void sendAccountDeletionEmail(String toEmail, String firstName) {
        String content = "<p style='color:#9F1239;'>Fiókod és minden adatod törlésre került a rendszerünkből.</p>";
        sendHtmlEmail(toEmail, "Fiók törölve", getTemplate(firstName, content));
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            System.err.println("Email küldési hiba: " + e.getMessage());
        }
    }
}