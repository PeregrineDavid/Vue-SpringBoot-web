package com.example.cms.article.dto;

import com.example.cms.article.entity.Article;

import java.time.LocalDateTime;

public record ArticleDto(Long id, String title, String slug, String summary, String content,
                         String coverUrl, Long categoryId, String status, LocalDateTime publishedAt,
                         Long viewCount, LocalDateTime createdAt) {

    public static ArticleDto from(Article article) {
        return new ArticleDto(article.getId(), article.getTitle(), article.getSlug(), article.getSummary(),
                article.getContent(), article.getCoverUrl(), article.getCategoryId(), article.getStatus(),
                article.getPublishedAt(), article.getViewCount(), article.getCreatedAt());
    }

    /** 公开列表不返回正文，减少响应体积。 */
    public static ArticleDto summary(Article article) {
        return new ArticleDto(article.getId(), article.getTitle(), article.getSlug(), article.getSummary(),
                null, article.getCoverUrl(), article.getCategoryId(), article.getStatus(),
                article.getPublishedAt(), article.getViewCount(), article.getCreatedAt());
    }
}
