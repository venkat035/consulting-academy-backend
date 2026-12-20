package com.apexforge.academy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TestimonialRepository extends JpaRepository<Models.Testimonial, Long> {
  List<Models.Testimonial> findByPublishedTrueAndActiveTrueOrderBySortOrderAsc();
}
