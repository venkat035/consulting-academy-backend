package com.apexforge.academy;

import java.util.Deque;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

  record ForgotRequest(@NotBlank @Email @Size(max = 180) String email) {}

  record ResetRequest(@NotBlank @Size(max = 128) String token,
                      @NotBlank @Size(min = 8, max = 100) String newPassword) {}

  private final PasswordResetService resetService;
  private final Map<String, Deque<Long>> attempts = new java.util.concurrent.ConcurrentHashMap<>();

  public PasswordResetController(PasswordResetService resetService) { this.resetService = resetService; }

  @PostMapping("/forgot-password")
  public Map<String, String> forgot(@Valid @RequestBody ForgotRequest request, HttpServletRequest servletRequest) {
    String ip = servletRequest.getRemoteAddr();
    if (limited(ip)) return Map.of("message", "If an active account matches that email, reset instructions will be sent.");
    try { resetService.requestReset(request.email()); }
    catch (RuntimeException ignored) { }
    return Map.of("message", "If an active account matches that email, reset instructions will be sent.");
  }

  @PostMapping("/reset-password")
  public Map<String, String> reset(@Valid @RequestBody ResetRequest request) {
    try { resetService.resetPassword(request.token(), request.newPassword()); }
    catch (IllegalArgumentException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reset link is invalid or expired");
    }
    return Map.of("message", "Password reset. You can now sign in.");
  }

  private boolean limited(String ip) {
    long now = System.currentTimeMillis();
    java.util.Deque<Long> queue = attempts.computeIfAbsent(ip, ignored -> new java.util.ArrayDeque<>());
    synchronized (queue) {
      while (!queue.isEmpty() && now - queue.peekFirst() > 900_000) queue.removeFirst();
      if (queue.size() >= 5) return true;
      queue.addLast(now);
      return false;
    }
  }
}
