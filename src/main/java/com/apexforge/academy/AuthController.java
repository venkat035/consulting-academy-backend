package com.apexforge.academy;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  record SignupReq(
      @NotBlank @Pattern(regexp = "^[A-Za-z0-9_]{4,30}$", message = "4-30 letters, numbers or underscore") String userId,
      @Email @Size(max = 180) String email,
      @NotBlank @Size(min = 8, max = 100) String password,
      @Size(max = 60) String displayName,
      @Pattern(regexp = "^(USER|INSTRUCTOR)$", message = "Role must be USER or INSTRUCTOR") String role) {}

  record LoginReq(
      @NotBlank @Pattern(regexp = "^[A-Za-z0-9_]{4,30}$") String userId,
      @NotBlank @Size(max = 100) String password) {}

  record ChangeReq(
      @NotBlank @Size(min = 8, max = 100) String oldPassword,
      @NotBlank @Size(min = 8, max = 100) String newPassword) {}

  record ProfileReq(@Size(max = 60) String displayName,
                    @Email @Size(max = 180) String email) {}

  private final UserRepository users;
  private final PasswordEncoder enc;
  private final JwtService jwt;
  private final PasswordResetService passwordResets;
  private final Map<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

  public AuthController(UserRepository users, PasswordEncoder enc, JwtService jwt, PasswordResetService passwordResets) {
    this.users = users; this.enc = enc; this.jwt = jwt; this.passwordResets = passwordResets;
  }

  private boolean limited(String key) {
    long now = System.currentTimeMillis();
    Deque<Long> d = attempts.computeIfAbsent(key, k -> new ArrayDeque<>());
    synchronized (d) {
      while (!d.isEmpty() && now - d.peekFirst() > 900_000) d.pollFirst();
      if (d.size() >= 10) return true;
      d.addLast(now);
      return false;
    }
  }

  private Map<String, String> session(Models.AppUser u) {
    return Map.of("token", jwt.create(u.userId, u.role.name()), "userId", u.userId, "role", u.role.name(),
        "displayName", u.displayName == null || u.displayName.isBlank() ? u.userId : u.displayName,
        "email", u.email == null ? "" : u.email, "active", String.valueOf(u.active));
  }

  @PostMapping("/signup")
  public Map<String, String> signup(@Valid @RequestBody SignupReq r) {
    if (users.findByUserId(r.userId()) != null)
        throw new ResponseStatusException(HttpStatus.CONFLICT, "That user ID is taken");
    if (users.findByEmail(r.email()) != null)
      throw new ResponseStatusException(HttpStatus.CONFLICT, "That email is already registered");

    Models.Role role = Models.Role.valueOf(r.role());
    Models.AppUser u = new Models.AppUser();
    u.userId = r.userId();
    u.email = r.email().toLowerCase(Locale.ROOT);
    u.displayName = r.displayName() == null ? "" : r.displayName().trim();
    u.passwordHash = enc.encode(r.password());
    u.role = role;
    u.active = true;
    return session(users.save(u));
  }

  @PostMapping("/login")
  public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginReq r, HttpServletRequest req) {
    if (limited(req.getRemoteAddr() + ":" + r.userId()))
      return ResponseEntity.status(429).body(Map.of("error", "Too many attempts. Try again in 15 minutes."));

    var u = users.findByUserId(r.userId());
    if (u == null || !u.active || !enc.matches(r.password(), u.passwordHash))
      return ResponseEntity.status(401).body(Map.of("error", "Invalid user ID or password"));

    return ResponseEntity.ok(session(u));
  }

  @GetMapping("/me")
  public Map<String, String> me(Authentication auth) {
    var u = users.findByUserId(auth.getName());
    if (u == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found");
    return session(u);
  }

  @PostMapping("/change-password")
  public Map<String, String> change(@Valid @RequestBody ChangeReq r, Authentication auth) {
    var u = users.findByUserId(auth.getName());
    if (u == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found");
    if (r.oldPassword() == null || !enc.matches(r.oldPassword(), u.passwordHash))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
    u.passwordHash = enc.encode(r.newPassword());
    u.updatedAt = java.time.Instant.now();
    users.save(u);
    passwordResets.invalidateForUser(u.userId);
    return Map.of("status", "ok");
  }

  @PutMapping("/profile")
  public Map<String, String> updateProfile(@Valid @RequestBody ProfileReq r, Authentication auth) {
    var u = users.findByUserId(auth.getName());
    if (u == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found");
    u.displayName = r.displayName() == null ? "" : r.displayName().trim();
    u.email = r.email().toLowerCase(Locale.ROOT);
    u.updatedAt = java.time.Instant.now();
    users.save(u);
    return Map.of("userId", u.userId, "displayName", u.displayName.isBlank() ? u.userId : u.displayName,
        "email", u.email == null ? "" : u.email, "role", u.role.name());
  }
}
