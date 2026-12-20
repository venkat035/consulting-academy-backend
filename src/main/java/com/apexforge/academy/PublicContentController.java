package com.apexforge.academy;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/public")
public class PublicContentController {

  private final SiteSettingRepository siteSettings;
  private final ServiceRepository services;
  private final CaseStudyRepository caseStudies;
  private final TestimonialRepository testimonials;
  private final BlogArticleRepository blogArticles;
  private final ObjectMapper objectMapper;

  public PublicContentController(SiteSettingRepository siteSettings,
                                 ServiceRepository services,
                                 CaseStudyRepository caseStudies,
                                 TestimonialRepository testimonials,
                                 BlogArticleRepository blogArticles,
                                 ObjectMapper objectMapper) {
    this.siteSettings = siteSettings;
    this.services = services;
    this.caseStudies = caseStudies;
    this.testimonials = testimonials;
    this.blogArticles = blogArticles;
    this.objectMapper = objectMapper;
  }

  /* ---------- Settings ---------- */

  @GetMapping("/settings")
  public Map<String, String> getSettings() {
    List<Models.SiteSetting> all = siteSettings.findAll();
    Map<String, String> result = new LinkedHashMap<>();
    for (Models.SiteSetting s : all) {
      result.put(s.key, s.value == null ? "" : s.value);
    }
    return result;
  }

  /* ---------- Sections ---------- */

  @GetMapping("/sections")
  public List<Dtos.SectionDto> getSections() {
    List<Models.SiteSetting> all = siteSettings.findAll();
    List<Dtos.SectionDto> sections = new ArrayList<>();
    int sortOrder = 0;
    for (Models.SiteSetting s : all) {
      if (s.key != null && s.key.startsWith("section:")) {
        String type = s.key.substring("section:".length());
        String content = s.value == null ? "" : s.value;
        sections.add(new Dtos.SectionDto(
            s.id, type, type, content, null, null, sortOrder++));
      }
    }
    return sections;
  }

  /* ---------- Services ---------- */

  @GetMapping("/services")
  public List<Dtos.ServiceDto> getServices() {
    return services.findByPublishedTrueAndActiveTrueOrderBySortOrderAsc().stream()
        .map(this::toServiceDto)
        .collect(Collectors.toList());
  }

  @GetMapping("/services/{slug}")
  public Dtos.ServiceDto getService(@PathVariable String slug) {
    Models.Service svc = services.findBySlug(slug);
    if (svc == null || !svc.published || !svc.active) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found");
    }
    return toServiceDto(svc);
  }

  private Dtos.ServiceDto toServiceDto(Models.Service s) {
    return new Dtos.ServiceDto(
        s.id, s.title, s.slug, s.description, s.iconName, s.thumbnailUrl,
        parseList(s.engagementOptions), parseList(s.benefits),
        parseList(s.technologies), parseList(s.deliverables), s.sortOrder);
  }

  /* ---------- Case Studies ---------- */

  @GetMapping("/case-studies")
  public List<Dtos.CaseStudyDto> getCaseStudies(
      @RequestParam(required = false) String industry) {
    List<Models.CaseStudy> list;
    if (industry != null && !industry.isBlank()) {
      list = caseStudies.findByIndustryAndPublishedTrueAndActiveTrue(industry);
    } else {
      list = caseStudies.findByPublishedTrueAndActiveTrueOrderBySortOrderAsc();
    }
    return list.stream().map(this::toCaseStudyDto).collect(Collectors.toList());
  }

  @GetMapping("/case-studies/{slug}")
  public Dtos.CaseStudyDto getCaseStudy(@PathVariable String slug) {
    Models.CaseStudy cs = caseStudies.findBySlug(slug);
    if (cs == null || !cs.published || !cs.active) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Case study not found");
    }
    return toCaseStudyDto(cs);
  }

  private Dtos.CaseStudyDto toCaseStudyDto(Models.CaseStudy cs) {
    return new Dtos.CaseStudyDto(
        cs.id, cs.title, cs.slug, cs.clientName, cs.industry, cs.challenge,
        cs.solution, cs.architectureOverview, parseList(cs.technologies),
        parseList(cs.outcomes), cs.featuredImageUrl, cs.sortOrder);
  }

  /* ---------- Testimonials ---------- */

  @GetMapping("/testimonials")
  public List<Dtos.TestimonialDto> getTestimonials() {
    return testimonials.findByPublishedTrueAndActiveTrueOrderBySortOrderAsc().stream()
        .map(this::toTestimonialDto)
        .collect(Collectors.toList());
  }

  private Dtos.TestimonialDto toTestimonialDto(Models.Testimonial t) {
    return new Dtos.TestimonialDto(
        t.id, t.name, t.role, t.company, t.content, t.avatarUrl, t.rating, t.sortOrder);
  }

  /* ---------- Blog ---------- */

  @GetMapping("/blog")
  public List<Dtos.BlogArticleDto> getBlog(
      @RequestParam(required = false) String category) {
    List<Models.BlogArticle> list;
    if (category != null && !category.isBlank()) {
      list = blogArticles.findByCategoryAndPublishedTrueAndActiveTrue(category);
    } else {
      list = blogArticles.findByPublishedTrueAndActiveTrueOrderByPublishedAtDesc();
    }
    return list.stream().map(this::toBlogDto).collect(Collectors.toList());
  }

  @GetMapping("/blog/{slug}")
  public Dtos.BlogArticleDto getBlogBySlug(@PathVariable String slug) {
    Models.BlogArticle article = blogArticles.findBySlug(slug);
    if (article == null || !article.published || !article.active) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found");
    }
    return toBlogDto(article);
  }

  private Dtos.BlogArticleDto toBlogDto(Models.BlogArticle a) {
    return new Dtos.BlogArticleDto(
        a.id, a.title, a.slug, a.excerpt, a.content, a.coverImageUrl,
        a.authorName, a.readTimeMinutes, parseList(a.tags), a.category, a.publishedAt);
  }

  /* ---------- Helpers ---------- */

  @SuppressWarnings("unchecked")
  private List<String> parseList(String json) {
    if (json == null || json.isBlank()) return List.of();
    try {
      List<String> parsed = objectMapper.readValue(json, List.class);
      return parsed == null ? List.of() : parsed;
    } catch (Exception e) {
      return List.of();
    }
  }
}
