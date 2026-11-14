package com.example.cms.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "分类名称不能为空")
        @Size(max = 64, message = "分类名称过长")
        String name,

        @Size(max = 160, message = "slug 过长")
        String slug,

        Integer sortOrder) {
}
