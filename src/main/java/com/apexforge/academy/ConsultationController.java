package com.apexforge.academy;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

  private final ConsultationSlotRepository slots;
  private final ConsultationRepository consultations;
  private final AuditService audit;
  private final JavaMailSender mailSender;
  private final String mailFrom;
  private final Map<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

  public ConsultationController(ConsultationSlotRepository slots, ConsultationRepository consultations,
                                AuditService audit, JavaMailSender mailSender,
                                @org.springframework.beans.factory.annotation.Value("${app.mail.from:}") String mailFrom) {
    this.slots = slots;
    this.consultations = consultations;
    this.audit = audit;
    this.mailSender = mailSender;
    this.mailFrom = mailFrom;
  }

  public record BookingRequest(
      @NotBlank @Size(max = 200) String name,
      @NotBlank @Email @Size(max = 180) String email,
      Long slotId,
      @Size(max = 500) String notes
  ) {}

  @GetMapping("/slots")
  public List<Map<String, Object>> getSlots() {
    Instant now = Instant.now();
    List<Models.ConsultationSlot> available = slots.findByActiveTrueAndSlotTimeAfterOrderBySlotTimeAsc(now);
    List<Map<String, Object>> result = new ArrayList<>();
    for (Models.ConsultationSlot s : available) {
      boolean isAvailable = s.currentBookings < s.maxBookings;
      result.add(Map.of(
          "id", s.id,
          "slotTime", s.slotTime,
          "isAvailable", isAvailable,
          "maxBookings", s.maxBookings,
          "currentBookings", s.currentBookings
      ));
    }
    return result;
  }

  @PostMapping("/book")
  @Transactional
  public Map<String, Object> bookConsultation(@Valid @RequestBody BookingRequest request,
                                              jakarta.servlet.http.HttpServletRequest servletRequest) {
    String ip = servletRequest.getRemoteAddr();
    if (limited(ip)) {
      throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many booking attempts. Try again later.");
    }

    Models.ConsultationSlot slot = slots.findById(request.slotId).orElse(null);
    if (slot == null || !slot.active || slot.slotTime.isBefore(Instant.now())) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Consultation slot not found or unavailable");
    }
    if (slot.currentBookings >= slot.maxBookings) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "This consultation slot is fully booked");
    }

    Models.Consultation consultation = new Models.Consultation();
    consultation.email = request.email.toLowerCase(java.util.Locale.ROOT);
    consultation.name = request.name;
    consultation.slotTime = slot.slotTime;
    consultation.notes = request.notes == null ? "" : request.notes.trim();
    consultation.status = Models.ConsultationStatus.REQUESTED;
    consultation.createdAt = Instant.now();

    consultations.save(consultation);

    slot.currentBookings = slot.currentBookings + 1;
    slots.save(slot);

    audit.log("CONSULTATION_BOOKED", consultation.id.toString(),
        "Consultation booked by " + consultation.name + " (" + consultation.email + ") at " + slot.slotTime);

    try {
      if (mailSender != null && mailFrom != null && !mailFrom.isBlank()) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(request.email);
        msg.setFrom(mailFrom);
        msg.setSubject("Consultation Booking Confirmed - ApexForge Academy");
        msg.setText("Hello " + request.name + ",\n\n"
            + "Your consultation has been booked for " + slot.slotTime + ".\n"
            + "We will send you a confirmation with meeting details shortly.\n\n"
            + "Best regards,\nApexForge Consulting & Academy");
        mailSender.send(msg);
      } else {
        System.out.println("[DEV] Consultation booked: " + request.name + " (" + request.email + ") at " + slot.slotTime);
      }
    } catch (Exception ignored) {
      System.out.println("[DEV] Consultation booked: " + request.name + " (" + request.email + ") at " + slot.slotTime);
    }

    return Map.of(
        "id", consultation.id,
        "slotTime", consultation.slotTime,
        "status", consultation.status.name(),
        "message", "Consultation booked successfully. You will receive a confirmation email."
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
