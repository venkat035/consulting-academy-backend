package com.apexforge.academy;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Models {

  public enum Role { USER, INSTRUCTOR, ADMIN }

  public enum InquiryStatus { NEW, IN_REVIEW, PROPOSAL_SENT, ACTIVE, COMPLETED, ARCHIVED }

  public enum ConsultationStatus { REQUESTED, CONFIRMED, COMPLETED, CANCELLED }

  public enum EnrollmentStatus { ACTIVE, COMPLETED, CANCELLED, REFUNDED }

  public enum LessonType { VIDEO, TEXT, DOWNLOAD, QUIZ }

  public enum OrderStatus { PENDING, COMPLETED, FAILED, REFUNDED }

  public enum PaymentStatus { PENDING, PAID, FAILED, REFUNDED }

  @Entity
  @Table(name = "app_users")
  public static class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true, nullable = false, length = 60)
    public String userId;

    @Column(unique = true, nullable = false, length = 180)
    public String email;

    @Column(length = 80)
    public String displayName;

    @Column(nullable = false)
    public String passwordHash;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    public Role role = Role.USER;

    @Column(nullable = false)
    public boolean active = true;

    public Instant createdAt = Instant.now();
    public Instant updatedAt = Instant.now();
  }

  @Entity
  @Table(name = "password_reset_tokens")
  public static class PasswordResetToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 180)
    public String email;

    @Column(nullable = false, length = 255)
    public String tokenHash;

    @Column(nullable = false)
    public Instant expiry;

    @Column(nullable = false)
    public boolean used = false;
  }

  @Entity
  @Table(name = "audit_logs")
  public static class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Instant timestamp = Instant.now();

    @Column(nullable = false, length = 100)
    public String action;

    @Column(length = 80)
    public String userId;

    @Column(length = 1000)
    public String details;
  }

  @Entity
  @Table(name = "site_settings")
  public static class SiteSetting {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "setting_key", unique = true, nullable = false, length = 100)
    public String key;

    @Column(name = "setting_value", length = 2000)
    public String value;

    public Instant updatedAt = Instant.now();
  }

  @Entity
  @Table(name = "categories")
  public static class Category {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 100)
    public String name;

    @Column(unique = true, nullable = false, length = 100)
    public String slug;

    @Column(length = 500)
    public String description;

    public Integer sortOrder = 0;
    public boolean active = true;
  }

  @Entity
  @Table(name = "courses")
  public static class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(unique = true, nullable = false, length = 200)
    public String slug;

    @Column(length = 5000)
    public String description;

    @Column(length = 500)
    public String thumbnailUrl;

    @Column(nullable = false)
    public boolean active = true;

    @Column(nullable = false)
    public boolean published = false;

    @Column(nullable = false)
    public boolean free = false;

    @Column(nullable = false)
    public Double price = 0.0;

    @Column(length = 10)
    public String currency = "INR";

    @ManyToOne
    @JoinColumn(name = "category_id")
    public Category category;

    @Column(length = 100)
    public String level; // BEGINNER, INTERMEDIATE, ADVANCED

    @Column(length = 500)
    public String instructorName;

    public Instant createdAt = Instant.now();
    public Instant updatedAt = Instant.now();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<Module> modules = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<Enrollment> enrollments = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<Review> reviews = new ArrayList<>();
  }

  @Entity
  @Table(name = "modules")
  public static class Module {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    public Course course;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(length = 1000)
    public String description;

    public Integer sortOrder = 0;

    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<Lesson> lessons = new ArrayList<>();
  }

  @Entity
  @Table(name = "lessons")
  public static class Lesson {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "module_id")
    public Module module;

    @Column(nullable = false, length = 200)
    public String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public LessonType type = LessonType.TEXT;

    @Column(length = 5000)
    public String content; // markdown or text

    @Column(length = 500)
    public String videoUrl;

    @Column(length = 500)
    public String resourceUrl;

    public Integer sortOrder = 0;

    public Integer durationMinutes = 0;

    public boolean freePreview = false;
  }

  @Entity
  @Table(name = "enrollments")
  public static class Enrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    public AppUser user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    public Course course;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public EnrollmentStatus status = EnrollmentStatus.ACTIVE;

    public Instant enrolledAt = Instant.now();
    public Instant completedAt = null;

    public Double progressPercent = 0.0;

    @OneToMany(mappedBy = "enrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<LessonProgress> lessonProgress = new ArrayList<>();

    @OneToMany(mappedBy = "enrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<Certificate> certificates = new ArrayList<>();
  }

  @Entity
  @Table(name = "lesson_progress")
  public static class LessonProgress {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "enrollment_id")
    public Enrollment enrollment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lesson_id")
    public Lesson lesson;

    @Column(nullable = false)
    public boolean completed = false;

    public Instant completedAt = null;

    @Column(length = 2000)
    public String notes; // personal student notes
  }

  @Entity
  @Table(name = "certificates")
  public static class Certificate {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true, nullable = false, length = 100)
    public String code;

    @ManyToOne(optional = false)
    @JoinColumn(name = "enrollment_id")
    public Enrollment enrollment;

    public Instant issuedAt = Instant.now();
  }

  @Entity
  @Table(name = "reviews")
  public static class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    public Course course;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    public AppUser user;

    @Column(nullable = false)
    public Integer rating; // 1-5

    @Column(length = 2000)
    public String comment;

    public Instant createdAt = Instant.now();
  }

  @Entity
  @Table(name = "inquiries")
  public static class Inquiry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 120)
    public String name;

    @Column(nullable = false, length = 180)
    public String email;

    @Column(length = 200)
    public String company;

    @Column(length = 200)
    public String serviceInterest;

    @Column(length = 100)
    public String budgetRange;

    @Column(length = 100)
    public String timeline;

    @Column(length = 5000)
    public String projectDetails;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public InquiryStatus status = InquiryStatus.NEW;

    @Column(length = 100)
    public String assignedTo;

    @Column(length = 2000)
    public String internalNotes;

    public Instant createdAt = Instant.now();
    public Instant updatedAt = Instant.now();
  }

  @Entity
  @Table(name = "consultations")
  public static class Consultation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 180)
    public String email;

    @Column(nullable = false, length = 200)
    public String name;

    @Column(nullable = false)
    public Instant slotTime;

    @Column(length = 500)
    public String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public ConsultationStatus status = ConsultationStatus.REQUESTED;

    public Instant createdAt = Instant.now();
  }

  @Entity
  @Table(name = "orders")
  public static class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true, nullable = false, length = 100)
    public String orderId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    public AppUser user;

    @Column(nullable = false)
    public Double amount = 0.0;

    @Column(nullable = false, length = 10)
    public String currency = "INR";

    @Column(length = 100)
    public String couponCode;

    @Column(nullable = false)
    public Double discountAmount = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public OrderStatus status = OrderStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public PaymentStatus paymentStatus = PaymentStatus.PENDING;

    public Instant createdAt = Instant.now();
    public Instant updatedAt = Instant.now();
  }

  @Entity
  @Table(name = "coupons")
  public static class Coupon {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true, nullable = false, length = 50)
    public String code;

    @Column(nullable = false)
    public Double discountPercent = 0.0;

    @Column(nullable = false)
    public Double discountAmount = 0.0;

    @Column(nullable = false)
    public boolean active = true;

    public Instant expiresAt = null;
  }

  @Entity
  @Table(name = "quizzes")
  public static class Quiz {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    public Course course;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(length = 500)
    public String description;

    @Column(nullable = false)
    public Integer passingScore = 70;

    @Column(nullable = false)
    public Integer timeLimitMinutes = 30;

    @Column(nullable = false)
    public boolean active = true;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<QuizQuestion> questions = new ArrayList<>();
  }

  @Entity
  @Table(name = "quiz_questions")
  public static class QuizQuestion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "quiz_id")
    public Quiz quiz;

    @Column(nullable = false, length = 1000)
    public String questionText;

    @Column(nullable = false, length = 500)
    public String optionA;

    @Column(nullable = false, length = 500)
    public String optionB;

    @Column(nullable = false, length = 500)
    public String optionC;

    @Column(nullable = false, length = 500)
    public String optionD;

    @Column(nullable = false)
    public Character correctAnswer; // A, B, C, or D

    public Integer sortOrder = 0;
  }

  @Entity
  @Table(name = "services")
  public static class Service {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(unique = true, nullable = false, length = 200)
    public String slug;

    @Column(length = 5000)
    public String description;

    @Column(length = 500)
    public String iconName;

    @Column(length = 500)
    public String thumbnailUrl;

    @Column(length = 500)
    public String engagementOptions; // JSON: ["Fixed-Scope", "Dedicated Team", "Advisory Retainer"]

    @Column(length = 2000)
    public String benefits; // JSON: ["Benefit 1", "Benefit 2"]

    @Column(length = 2000)
    public String technologies; // JSON: ["Java", "React", "AWS"]

    @Column(length = 2000)
    public String deliverables; // JSON: ["Deliverable 1", "Deliverable 2"]

    public Integer sortOrder = 0;

    @Column(nullable = false)
    public boolean active = true;

    @Column(nullable = false)
    public boolean published = false;

    public Instant createdAt = Instant.now();
    public Instant updatedAt = Instant.now();
  }

  @Entity
  @Table(name = "case_studies")
  public static class CaseStudy {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(unique = true, nullable = false, length = 200)
    public String slug;

    @Column(length = 200)
    public String clientName; // Marked as demo where applicable

    @Column(length = 100)
    public String industry;

    @Column(length = 5000)
    public String challenge;

    @Column(length = 5000)
    public String solution;

    @Column(length = 2000)
    public String architectureOverview;

    @Column(length = 2000)
    public String technologies; // JSON: ["Java", "React", "PostgreSQL"]

    @Column(length = 2000)
    public String outcomes; // JSON: ["Outcome 1", "Outcome 2"]

    @Column(length = 500)
    public String featuredImageUrl;

    public Integer sortOrder = 0;

    @Column(nullable = false)
    public boolean active = true;

    @Column(nullable = false)
    public boolean published = false;

    public Instant createdAt = Instant.now();
    public Instant updatedAt = Instant.now();
  }

  @Entity
  @Table(name = "testimonials")
  public static class Testimonial {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 200)
    public String name;

    @Column(length = 200)
    public String role;

    @Column(length = 200)
    public String company;

    @Column(length = 5000)
    public String content;

    @Column(length = 500)
    public String avatarUrl;

    @Column(nullable = false)
    public Integer rating = 5;

    public Integer sortOrder = 0;

    @Column(nullable = false)
    public boolean active = true;

    @Column(nullable = false)
    public boolean published = false;

    public Instant createdAt = Instant.now();
  }

  @Entity
  @Table(name = "blog_articles")
  public static class BlogArticle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(unique = true, nullable = false, length = 200)
    public String slug;

    @Column(length = 1000)
    public String excerpt;

    @Column(length = 10000)
    public String content;

    @Column(length = 500)
    public String coverImageUrl;

    @Column(nullable = false, length = 100)
    public String authorName;

    @Column(nullable = false)
    public Integer readTimeMinutes = 5;

    @Column(length = 500)
    public String tags; // JSON: ["Java", "Spring Boot", "Architecture"]

    @Column(length = 100)
    public String category;

    public Instant publishedAt = Instant.now();

    @Column(nullable = false)
    public boolean active = true;

    @Column(nullable = false)
    public boolean published = false;

    public Instant createdAt = Instant.now();
    public Instant updatedAt = Instant.now();
  }

  @Entity
  @Table(name = "consultation_slots")
  public static class ConsultationSlot {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Instant slotTime;

    @Column(nullable = false)
    public Integer maxBookings = 1;

    @Column(nullable = false)
    public Integer currentBookings = 0;

    @Column(nullable = false)
  public boolean active = true;

  public Instant createdAt = Instant.now();
  }

  @Entity
  @Table(name = "quiz_attempts")
  public static class QuizAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "enrollment_id")
    public Enrollment enrollment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "quiz_id")
    public Quiz quiz;

    public Integer score;
    public Integer totalQuestions;
    public boolean passed;

    public Instant attemptedAt = Instant.now();
  }
}
