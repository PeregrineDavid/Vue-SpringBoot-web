package com.example.cms.article.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ArticleRequest(
        @NotBlank(message = "标题不能为空")
        @Size(max = 200, message = "标题过长")
        String title,

        @Size(max = 160, message = "slug 过长")
        String slug,

        @Size(max = 500, message = "摘要过长")
        String summary,

        String content,

        @Size(max = 500)
        String coverUrl,

        Long categoryId,

        @Pattern(regexp = "draft|published|offline", message = "状态只能是 draft/published/offline")
        String status) {
}
