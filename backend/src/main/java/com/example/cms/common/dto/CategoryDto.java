package com.example.cms.common.dto;

public record CategoryDto(Long id, String name, String slug, Integer sortOrder, String type) {
}
