package com.apexforge.academy;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InquiryRepository extends JpaRepository<Models.Inquiry, Long> {
  java.util.List<Models.Inquiry> findAllByOrderByCreatedAtDesc();
  java.util.List<Models.Inquiry> findByStatus(Models.InquiryStatus status);
}
