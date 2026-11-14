package com.example.cms.product.dto;

import com.example.cms.product.entity.Product;

import java.time.LocalDateTime;

public record ProductDto(Long id, String name, String slug, String summary, String content,
                         String coverUrl, Long categoryId, String priceDisplay, String status,
                         LocalDateTime publishedAt, Integer sortOrder, LocalDateTime createdAt) {

    public static ProductDto from(Product product) {
        return new ProductDto(product.getId(), product.getName(), product.getSlug(), product.getSummary(),
                product.getContent(), product.getCoverUrl(), product.getCategoryId(), product.getPriceDisplay(),
                product.getStatus(), product.getPublishedAt(), product.getSortOrder(), product.getCreatedAt());
    }

    public static ProductDto summary(Product product) {
        return new ProductDto(product.getId(), product.getName(), product.getSlug(), product.getSummary(),
                null, product.getCoverUrl(), product.getCategoryId(), product.getPriceDisplay(),
                product.getStatus(), product.getPublishedAt(), product.getSortOrder(), product.getCreatedAt());
    }
}
