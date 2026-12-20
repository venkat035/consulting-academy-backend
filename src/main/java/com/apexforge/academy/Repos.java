package com.apexforge.academy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

public class Repos {

  @Repository
  public interface Users extends JpaRepository<Models.AppUser, Long> {
    boolean existsByUserId(String userId);
    Models.AppUser findByUserId(String userId);
    Models.AppUser findByEmail(String email);
    List<Models.AppUser> findByRole(Models.Role role);
    List<Models.AppUser> findByActiveTrue();
    @Query("SELECT u FROM Models.AppUser u WHERE u.userId LIKE %:q% OR u.email LIKE %:q% OR u.displayName LIKE %:q%")
    List<Models.AppUser> search(@Param("q") String q);
    List<Models.AppUser> findByOrderByCreatedAtDesc();
    List<Models.AppUser> lockActiveAdmins();
  }

  @Repository
  public interface Categories extends JpaRepository<Models.Category, Long> {
    Models.Category findBySlug(String slug);
    List<Models.Category> findByActiveTrueOrderBySortOrderAsc();
  }

  @Repository
  public interface Courses extends JpaRepository<Models.Course, Long> {
    List<Models.Course> findByPublishedTrueAndActiveTrueOrderByCreatedAtDesc();
    List<Models.Course> findByCategoryAndPublishedTrueAndActiveTrue(Models.Category category);
    List<Models.Course> findByFreeTrueAndPublishedTrueAndActiveTrue();
    Models.Course findBySlug(String slug);
    List<Models.Course> findByInstructorNameContainingIgnoreCase(String instructorName);
  }

  @Repository
  public interface Modules extends JpaRepository<Models.Module, Long> {
    List<Models.Module> findByCourseOrderBySortOrderAsc(Models.Course course);
  }

  @Repository
  public interface Lessons extends JpaRepository<Models.Lesson, Long> {
    List<Models.Lesson> findByModuleOrderBySortOrderAsc(Models.Module module);
  }

  @Repository
  public interface Enrollments extends JpaRepository<Models.Enrollment, Long> {
    List<Models.Enrollment> findByUser(Models.AppUser user);
    Models.Enrollment findByUserAndCourse(Models.AppUser user, Models.Course course);
    List<Models.Enrollment> findByCourse(Models.Course course);
  }

  @Repository
  public interface LessonProgress extends JpaRepository<Models.LessonProgress, Long> {
    Models.LessonProgress findByEnrollmentAndLesson(Models.Enrollment enrollment, Models.Lesson lesson);
  }

  @Repository
  public interface Certificates extends JpaRepository<Models.Certificate, Long> {
    Models.Certificate findByCode(String code);
    List<Models.Certificate> findByEnrollment(Models.Enrollment enrollment);
  }

  @Repository
  public interface Reviews extends JpaRepository<Models.Review, Long> {
    List<Models.Review> findByCourseOrderByCreatedAtDesc(Models.Course course);
    Models.Review findByCourseAndUser(Models.Course course, Models.AppUser user);
  }

  @Repository
  public interface Inquiries extends JpaRepository<Models.Inquiry, Long> {
    List<Models.Inquiry> findAllByOrderByCreatedAtDesc();
    List<Models.Inquiry> findByStatus(Models.InquiryStatus status);
  }

  @Repository
  public interface Consultations extends JpaRepository<Models.Consultation, Long> {
    List<Models.Consultation> findAllByOrderByCreatedAtDesc();
    List<Models.Consultation> findByEmail(String email);
  }

  @Repository
  public interface Orders extends JpaRepository<Models.Order, Long> {
    List<Models.Order> findByUser(Models.AppUser user);
    Models.Order findByOrderId(String orderId);
  }

  @Repository
  public interface Coupons extends JpaRepository<Models.Coupon, Long> {
    Models.Coupon findByCode(String code);
  }

  @Repository
  public interface Quizzes extends JpaRepository<Models.Quiz, Long> {
    Models.Quiz findByCourse(Models.Course course);
  }

  @Repository
  public interface QuizQuestions extends JpaRepository<Models.QuizQuestion, Long> {
    List<Models.QuizQuestion> findByQuizOrderBySortOrderAsc(Models.Quiz quiz);
  }

  @Repository
  public interface QuizAttempts extends JpaRepository<Models.QuizAttempt, Long> {
    List<Models.QuizAttempt> findByEnrollmentAndQuiz(Models.Enrollment enrollment, Models.Quiz quiz);
  }

  @Repository
  public interface SiteSettings extends JpaRepository<Models.SiteSetting, Long> {
    Models.SiteSetting findByKey(String key);
  }

  @Repository
  public interface PasswordResetTokens extends JpaRepository<Models.PasswordResetToken, Long> {
    Models.PasswordResetToken findByEmailAndUsedFalseAndExpiryAfter(String email, java.time.Instant expiry);
    List<Models.PasswordResetToken> findByEmail(String email);
  }

  @Repository
  public interface AuditLogs extends JpaRepository<Models.AuditLog, Long> {
    List<Models.AuditLog> findAllByOrderByTimestampDesc();
    List<Models.AuditLog> findByUserIdOrderByTimestampDesc(String userId);
  }

  @Repository
  public interface Services extends JpaRepository<Models.Service, Long> {
    List<Models.Service> findByPublishedTrueAndActiveTrueOrderBySortOrderAsc();
    Models.Service findBySlug(String slug);
  }

  @Repository
  public interface CaseStudies extends JpaRepository<Models.CaseStudy, Long> {
    List<Models.CaseStudy> findByPublishedTrueAndActiveTrueOrderBySortOrderAsc();
    List<Models.CaseStudy> findByIndustryAndPublishedTrueAndActiveTrue(String industry);
    Models.CaseStudy findBySlug(String slug);
  }

  @Repository
  public interface Testimonials extends JpaRepository<Models.Testimonial, Long> {
    List<Models.Testimonial> findByPublishedTrueAndActiveTrueOrderBySortOrderAsc();
  }

  @Repository
  public interface BlogArticles extends JpaRepository<Models.BlogArticle, Long> {
    List<Models.BlogArticle> findByPublishedTrueAndActiveTrueOrderByPublishedAtDesc();
    Models.BlogArticle findBySlug(String slug);
    List<Models.BlogArticle> findByCategoryAndPublishedTrueAndActiveTrue(String category);
  }

  @Repository
  public interface ConsultationSlots extends JpaRepository<Models.ConsultationSlot, Long> {
    List<Models.ConsultationSlot> findByActiveTrueAndSlotTimeAfterOrderBySlotTimeAsc(java.time.Instant now);
  }
}
