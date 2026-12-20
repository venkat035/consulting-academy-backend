package com.apexforge.academy;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository extends JpaRepository<Models.Service, Long> {
  java.util.List<Models.Service> findByPublishedTrueAndActiveTrueOrderBySortOrderAsc();
  Models.Service findBySlug(String slug);
}
