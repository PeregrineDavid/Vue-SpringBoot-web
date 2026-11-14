package com.example.cms.common.web;

import com.example.cms.common.Result;
import com.example.cms.common.dto.CategoryDto;
import com.example.cms.common.dto.CategoryRequest;
import com.example.cms.common.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/categories")
@Tag(name = "管理接口", description = "需要 JWT 与权限点")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('category:read')")
    @Operation(summary = "分类列表")
    public Result<List<CategoryDto>> list(@RequestParam String type) {
        return Result.ok(categoryService.list(type));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('category:write')")
    @Operation(summary = "新建分类")
    public Result<CategoryDto> create(@RequestParam String type, @Valid @RequestBody CategoryRequest request) {
        return Result.ok(categoryService.create(type, request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('category:write')")
    @Operation(summary = "更新分类")
    public Result<CategoryDto> update(@PathVariable Long id, @RequestParam String type,
                                      @Valid @RequestBody CategoryRequest request) {
        return Result.ok(categoryService.update(type, id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('category:write')")
    @Operation(summary = "删除分类（仍有内容时拒绝）")
    public Result<Void> delete(@PathVariable Long id, @RequestParam String type) {
        categoryService.delete(type, id);
        return Result.ok();
    }
}
