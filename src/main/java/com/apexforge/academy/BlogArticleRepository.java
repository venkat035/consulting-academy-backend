package com.apexforge.academy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlogArticleRepository extends JpaRepository<Models.BlogArticle, Long> {
  List<Models.BlogArticle> findByPublishedTrueAndActiveTrueOrderByPublishedAtDesc();
  Models.BlogArticle findBySlug(String slug);
  List<Models.BlogArticle> findByCategoryAndPublishedTrueAndActiveTrue(String category);
}
