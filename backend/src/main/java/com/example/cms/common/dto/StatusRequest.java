package com.example.cms.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StatusRequest(
        @NotBlank(message = "状态不能为空")
        @Pattern(regexp = "draft|published|offline", message = "状态只能是 draft/published/offline")
        String status) {
}
