package com.apexforge.academy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableJpaRepositories
public class Application {

  public static void main(String[] args) {
    SpringApplication.run(Application.class, args);
  }

  @Bean
  AdminBootstrap adminBootstrap(UserRepository users, PasswordEncoder enc,
                                @Value("${app.admin.user:admin}") String adminUser,
                                @Value("${app.admin.password:Nihira@2026}") String adminPassword) {
    return new AdminBootstrap(users, enc, adminUser, adminPassword);
  }

  static class AdminBootstrap {
    private final UserRepository users;
    private final PasswordEncoder enc;
    private final String adminUser;
    private final String adminPassword;

    AdminBootstrap(UserRepository users, PasswordEncoder enc, String adminUser, String adminPassword) {
      this.users = users; this.enc = enc; this.adminUser = adminUser; this.adminPassword = adminPassword;
    }

    @org.springframework.context.event.EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
    public void ensureAdmin() {
      if (adminUser == null || adminUser.isBlank() || adminPassword == null || adminPassword.isBlank()) return;
      if (users.existsByUserId(adminUser)) return;
      Models.AppUser u = new Models.AppUser();
      u.userId = adminUser;
      u.email = "admin@apexforge.academy";
      u.displayName = "System Administrator";
      u.passwordHash = enc.encode(adminPassword);
      u.role = Models.Role.ADMIN;
      u.active = true;
      users.save(u);
    }
  }
}
