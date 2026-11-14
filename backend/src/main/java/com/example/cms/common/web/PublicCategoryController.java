package com.example.cms.common.web;

import com.example.cms.common.Result;
import com.example.cms.common.dto.CategoryDto;
import com.example.cms.common.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/categories")
@Tag(name = "公开接口", description = "无需认证的公开接口")
public class PublicCategoryController {

    private final CategoryService categoryService;

    public PublicCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "分类列表")
    public Result<List<CategoryDto>> list(@RequestParam String type) {
        return Result.ok(categoryService.list(type));
    }
}
