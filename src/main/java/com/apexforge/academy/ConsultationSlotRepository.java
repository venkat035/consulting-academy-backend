package com.apexforge.academy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsultationSlotRepository extends JpaRepository<Models.ConsultationSlot, Long> {
  List<Models.ConsultationSlot> findByActiveTrueAndSlotTimeAfterOrderBySlotTimeAsc(java.time.Instant now);
}
