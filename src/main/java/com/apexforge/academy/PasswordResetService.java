package com.apexforge.academy;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetService {

  record ResetRecord(String email, String tokenHash, Instant expiry, boolean used) {}

  private final UserRepository users;
  private final JavaMailSender mailSender;
  private final AuditService audit;
  private final Map<String, ResetRecord> tokens = new HashMap<>();
  private final String resetBaseUrl;
  private final int tokenMinutes;
  private final String mailFrom;

  public PasswordResetService(UserRepository users, JavaMailSender mailSender, AuditService audit,
                              @Value("${app.mail.reset-base-url:http://localhost:5173/reset-password}") String resetBaseUrl,
                              @Value("${app.mail.reset-token-minutes:20}") int tokenMinutes,
                              @Value("${app.mail.from:}") String mailFrom) {
    this.users = users; this.mailSender = mailSender; this.audit = audit;
    this.resetBaseUrl = resetBaseUrl; this.tokenMinutes = tokenMinutes; this.mailFrom = mailFrom;
  }

  public void requestReset(String email) {
    var user = users.findByEmail(email.toLowerCase());
    if (user == null) return; // Non-enumerating: never reveal whether email exists

    String token = java.util.UUID.randomUUID().toString() + java.util.UUID.randomUUID().toString();
    String tokenHash = java.util.Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    Instant expiry = Instant.now().plusSeconds(tokenMinutes * 60L);
    tokens.put(token, new ResetRecord(email.toLowerCase(), tokenHash, expiry, false));

    audit.log("PASSWORD_RESET_REQUEST", user.userId, "Requested password reset for " + email);

    String resetUrl = resetBaseUrl + "?token=" + token;
    try {
      if (mailSender != null && mailFrom != null && !mailFrom.isBlank()) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setFrom(mailFrom);
        msg.setSubject("ApexForge Academy - Password Reset");
        msg.setText("Click here to reset your password: " + resetUrl + "\n\nThis link expires in " + tokenMinutes + " minutes.");
        mailSender.send(msg);
      } else {
        System.out.println("[DEV] Password reset link for " + email + ": " + resetUrl);
      }
    } catch (Exception ignored) {
      System.out.println("[DEV] Password reset link for " + email + ": " + resetUrl);
    }
  }

  public void resetPassword(String token, String newPassword) {
    ResetRecord record = tokens.get(token);
    if (record == null || record.used()) throw new IllegalArgumentException("Invalid or expired reset token");
    if (record.expiry().isBefore(Instant.now())) throw new IllegalArgumentException("Reset token has expired");

    var user = users.findByEmail(record.email());
    if (user == null) throw new IllegalArgumentException("User not found");
    user.passwordHash = new BCryptPasswordEncoder().encode(newPassword);
    users.save(user);

    record = new ResetRecord(record.email(), record.tokenHash(), record.expiry(), true);
    tokens.put(token, record);

    audit.log("PASSWORD_RESET_COMPLETED", user.userId, "Password reset completed");
  }

  public void invalidateForUser(String userId) {
    var user = users.findByUserId(userId);
    if (user != null) {
      tokens.values().removeIf(r -> r.email().equals(user.email.toLowerCase()));
      audit.log("TOKENS_INVALIDATED", userId, "All password reset tokens invalidated for user");
    }
  }

  public Set<String> getActiveTokenEmails() {
    return tokens.values().stream()
        .filter(r -> !r.used() && !r.expiry().isBefore(Instant.now()))
        .map(ResetRecord::email)
        .collect(java.util.stream.Collectors.toSet());
  }
}
