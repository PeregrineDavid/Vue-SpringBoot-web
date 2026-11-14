package com.example.cms.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank(message = "名称不能为空")
        @Size(max = 120, message = "名称过长")
        String name,

        @Size(max = 160, message = "slug 过长")
        String slug,

        @Size(max = 500, message = "摘要过长")
        String summary,

        String content,

        @Size(max = 500)
        String coverUrl,

        Long categoryId,

        @Size(max = 50)
        String priceDisplay,

        @Pattern(regexp = "draft|published|offline", message = "状态只能是 draft/published/offline")
        String status,

        Integer sortOrder) {
}
