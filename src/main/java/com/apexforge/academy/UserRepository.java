package com.apexforge.academy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<Models.AppUser, Long> {
  boolean existsByUserId(String userId);
  Models.AppUser findByUserId(String userId);
  Models.AppUser findByEmail(String email);
  List<Models.AppUser> findByRole(Models.Role role);
  List<Models.AppUser> findByActiveTrue();
  List<Models.AppUser> findByOrderByCreatedAtDesc();
}
