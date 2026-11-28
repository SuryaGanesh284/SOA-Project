package com.archivalia.auth.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Autowired(required = false)
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public boolean sendOtpEmail(String toEmail, String recipientName, String otpCode) {
        log.info("=================================================================");
        log.info(" [Archivalia Security] Verification OTP for {}: {}", toEmail, otpCode);
        log.info("=================================================================");

        // If no SMTP username is configured, operate in development safe mode
        if (mailUsername == null || mailUsername.trim().isEmpty() || mailSender == null) {
            log.info("SMTP username is not configured. OTP logged to console for development/demo safety.");
            return false;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(mailUsername, "Archivalia E-Library");
            helper.setTo(toEmail);
            helper.setSubject("Your Archivalia Verification Code: " + otpCode);

            String htmlBody = buildHtmlEmail(recipientName != null ? recipientName : "Learner", otpCode);
            helper.setText(htmlBody, true);

            mailSender.send(message);
            log.info("Verification OTP email successfully dispatched to {}", toEmail);
            return true;
        } catch (Exception ex) {
            log.warn("Failed to dispatch live email via SMTP: {}. Falling back to console OTP.", ex.getMessage());
            return false;
        }
    }

    private String buildHtmlEmail(String name, String otpCode) {
        return "<!DOCTYPE html>"
                + "<html>"
                + "<head><meta charset='UTF-8'></head>"
                + "<body style='margin:0;padding:24px;background-color:#F5F3ED;font-family:-apple-system,BlinkMacSystemFont,\"Segoe UI\",Roboto,sans-serif;color:#18181B;'>"
                + "  <table align='center' border='0' cellpadding='0' cellspacing='0' width='100%' style='max-width:540px;background:#FFFFFF;border-radius:16px;border:1px solid #E4E4E7;overflow:hidden;box-shadow:0 4px 12px rgba(0,0,0,0.05);'>"
                + "    <tr>"
                + "      <td style='padding:32px 32px 24px;background:#0F172A;text-align:center;'>"
                + "        <h1 style='margin:0;font-size:24px;font-weight:700;color:#F8FAFC;letter-spacing:-0.5px;'>Archivalia E-Library</h1>"
                + "        <p style='margin:6px 0 0;font-size:13px;color:#94A3B8;'>Enterprise Academic Knowledge Portal</p>"
                + "      </td>"
                + "    </tr>"
                + "    <tr>"
                + "      <td style='padding:32px;'>"
                + "        <h2 style='margin:0 0 12px;font-size:18px;font-weight:600;color:#0F172A;'>Verify Your Email Address</h2>"
                + "        <p style='margin:0 0 20px;font-size:14px;line-height:22px;color:#52525B;'>"
                + "          Hello <strong>" + sanitize(name) + "</strong>,<br/>"
                + "          Thank you for joining Archivalia. To complete your registration and activate your library card, please enter the one-time verification code below:"
                + "        </p>"
                + "        <div style='background:#F8FAFC;border:2px dashed #CBD5E1;border-radius:12px;padding:20px;text-align:center;margin:24px 0;'>"
                + "          <span style='font-size:32px;font-weight:700;letter-spacing:8px;color:#0F172A;font-family:monospace;'>" + otpCode + "</span>"
                + "          <p style='margin:8px 0 0;font-size:12px;color:#64748B;'>Valid for the next <strong>5 minutes</strong></p>"
                + "        </div>"
                + "        <p style='margin:0 0 12px;font-size:13px;line-height:20px;color:#71717A;'>"
                + "          If you did not request this code, no action is needed. Your account will not be activated without this verification."
                + "        </p>"
                + "        <hr style='border:none;border-top:1px solid #E4E4E7;margin:24px 0;'/>"
                + "        <p style='margin:0;font-size:11px;color:#A1A1AA;text-align:center;'>"
                + "          Archivalia Academic System &bull; Secured with Spring Cloud Microservices &bull; SOA Project"
                + "        </p>"
                + "      </td>"
                + "    </tr>"
                + "  </table>"
                + "</body>"
                + "</html>";
    }

    private String sanitize(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
