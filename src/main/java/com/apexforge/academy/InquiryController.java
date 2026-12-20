package com.apexforge.academy;

import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

  private final InquiryRepository inquiries;
  private final AuditService audit;
  private final JavaMailSender mailSender;
  private final String mailFrom;
  private final Map<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

  public InquiryController(InquiryRepository inquiries, AuditService audit,
                           JavaMailSender mailSender,
                           @org.springframework.beans.factory.annotation.Value("${app.mail.from:}") String mailFrom) {
    this.inquiries = inquiries;
    this.audit = audit;
    this.mailSender = mailSender;
    this.mailFrom = mailFrom;
  }

  public record InquiryRequest(
      @NotBlank @Size(max = 120) String name,
      @NotBlank @Email @Size(max = 180) String email,
      @Size(max = 50) String phone,
      @Size(max = 200) String company,
      @Size(max = 200) String serviceInterest,
      @Size(max = 100) String budgetRange,
      @Size(max = 100) String timeline,
      @NotBlank @Size(max = 5000) String projectDetails,
      boolean privacyConsent
  ) {}

  @PostMapping
  @Transactional
  public Map<String, Object> submitInquiry(@Valid @RequestBody InquiryRequest request,
                                           jakarta.servlet.http.HttpServletRequest servletRequest) {
    String ip = servletRequest.getRemoteAddr();
    if (limited(ip)) {
      throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many submissions. Try again later.");
    }
    if (!request.privacyConsent) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Privacy consent is required.");
    }

    Models.Inquiry inquiry = new Models.Inquiry();
    inquiry.name = request.name;
    inquiry.email = request.email.toLowerCase(java.util.Locale.ROOT);
    inquiry.company = request.company == null ? "" : request.company.trim();
    inquiry.serviceInterest = request.serviceInterest == null ? "" : request.serviceInterest.trim();
    inquiry.budgetRange = request.budgetRange == null ? "" : request.budgetRange.trim();
    inquiry.timeline = request.timeline == null ? "" : request.timeline.trim();
    inquiry.projectDetails = request.projectDetails;
    inquiry.status = Models.InquiryStatus.NEW;
    inquiry.createdAt = Instant.now();
    inquiry.updatedAt = Instant.now();

    inquiries.save(inquiry);

    audit.log("INQUIRY_SUBMITTED", inquiry.id.toString(),
        "New inquiry from " + inquiry.name + " (" + inquiry.email + ")");

    try {
      if (mailSender != null && mailFrom != null && !mailFrom.isBlank()) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(mailFrom);
        msg.setFrom(mailFrom);
        msg.setSubject("New Project Inquiry - " + inquiry.name);
        msg.setText("Name: " + inquiry.name + "\n"
            + "Email: " + inquiry.email + "\n"
            + "Company: " + inquiry.company + "\n"
            + "Service Interest: " + inquiry.serviceInterest + "\n"
            + "Budget: " + inquiry.budgetRange + "\n"
            + "Timeline: " + inquiry.timeline + "\n"
            + "Project Details: " + inquiry.projectDetails);
        mailSender.send(msg);
      } else {
        System.out.println("[DEV] New inquiry: " + inquiry.name + " (" + inquiry.email + ")");
      }
    } catch (Exception ignored) {
      System.out.println("[DEV] New inquiry: " + inquiry.name + " (" + inquiry.email + ")");
    }

    return Map.of(
        "id", inquiry.id,
        "status", inquiry.status.name(),
        "message", "Thank you for your inquiry. We will get back to you soon."
    );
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
