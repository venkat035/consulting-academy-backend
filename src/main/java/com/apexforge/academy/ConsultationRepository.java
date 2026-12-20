package com.apexforge.academy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsultationRepository extends JpaRepository<Models.Consultation, Long> {
  List<Models.Consultation> findAllByOrderByCreatedAtDesc();
  List<Models.Consultation> findByEmail(String email);
}
