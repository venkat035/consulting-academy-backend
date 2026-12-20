package com.apexforge.academy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CaseStudyRepository extends JpaRepository<Models.CaseStudy, Long> {
  List<Models.CaseStudy> findByPublishedTrueAndActiveTrueOrderBySortOrderAsc();
  List<Models.CaseStudy> findByIndustryAndPublishedTrueAndActiveTrue(String industry);
  Models.CaseStudy findBySlug(String slug);
}
