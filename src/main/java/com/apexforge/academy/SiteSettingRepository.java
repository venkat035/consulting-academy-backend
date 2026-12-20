package com.apexforge.academy;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SiteSettingRepository extends JpaRepository<Models.SiteSetting, Long> {
  Models.SiteSetting findByKey(String key);
}
