package com.apexforge.academy;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class Dtos {

  /* ---------- Site Settings ---------- */
  public record SiteSettingDto(String key, String value) {}

  /* ---------- Homepage Sections ---------- */
  public record SectionDto(
      Long id,
      String type,
      String title,
      String content,
      String imageUrl,
      String bannerUrl,
      Integer sortOrder
  ) {}

  /* ---------- Consulting Services ---------- */
  public record ServiceDto(
      Long id,
      String title,
      String slug,
      String description,
      String iconName,
      String thumbnailUrl,
      List<String> engagementOptions,
      List<String> benefits,
      List<String> technologies,
      List<String> deliverables,
      Integer sortOrder
  ) {}

  /* ---------- Case Studies ---------- */
  public record CaseStudyDto(
      Long id,
      String title,
      String slug,
      String clientName,
      String industry,
      String challenge,
      String solution,
      String architectureOverview,
      List<String> technologies,
      List<String> outcomes,
      String featuredImageUrl,
      Integer sortOrder
  ) {}

  /* ---------- Testimonials ---------- */
  public record TestimonialDto(
      Long id,
      String name,
      String role,
      String company,
      String content,
      String avatarUrl,
      Integer rating,
      Integer sortOrder
  ) {}

  /* ---------- Blog Articles ---------- */
  public record BlogArticleDto(
      Long id,
      String title,
      String slug,
      String excerpt,
      String content,
      String coverImageUrl,
      String authorName,
      Integer readTimeMinutes,
      List<String> tags,
      String category,
      Instant publishedAt
  ) {}

  /* ---------- Consultation Slots ---------- */
  public record ConsultationSlotDto(
      Long id,
      Instant slotTime,
      boolean isAvailable,
      Integer maxBookings,
      Integer currentBookings
  ) {}

  /* ---------- Inquiry ---------- */
  public record InquiryRequest(
      String name,
      String email,
      String phone,
      String company,
      String serviceInterest,
      String budgetRange,
      String timeline,
      String projectDetails,
      boolean privacyConsent
  ) {}

  public record InquiryResponse(
      Long id,
      String status,
      String message
  ) {}

  /* ---------- Consultation Booking ---------- */
  public record ConsultationBookingRequest(
      String name,
      String email,
      Long slotId,
      String notes
  ) {}

  public record ConsultationBookingResponse(
      Long id,
      Instant slotTime,
      String status,
      String message
  ) {}

  /* ---------- Generic responses ---------- */
  public static Map<String, Object> ok(Map<String, Object> data) {
    return data;
  }

  public static Map<String, String> message(String msg) {
    return Map.of("message", msg);
  }
}
