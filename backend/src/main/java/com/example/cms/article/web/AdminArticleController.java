package com.example.cms.article.web;

import com.example.cms.article.dto.ArticleDto;
import com.example.cms.article.dto.ArticleRequest;
import com.example.cms.article.service.ArticleService;
import com.example.cms.common.PageResult;
import com.example.cms.common.Result;
import com.example.cms.common.dto.StatusRequest;
import com.example.cms.common.query.PageQuery;
import com.example.cms.security.AuthUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/articles")
@Tag(name = "管理接口", description = "需要 JWT 与权限点")
public class AdminArticleController {

    private final ArticleService articleService;

    public AdminArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('article:read')")
    @Operation(summary = "文章列表（含草稿）")
    public Result<PageResult<ArticleDto>> list(@RequestParam(required = false) Integer page,
                                               @RequestParam(required = false) Integer size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String status,
                                               @RequestParam(required = false) String sort) {
        return Result.ok(articleService.listAdmin(PageQuery.of(page, size), keyword, status, sort));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('article:read')")
    @Operation(summary = "文章详情")
    public Result<ArticleDto> detail(@PathVariable Long id) {
        return Result.ok(articleService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('article:write')")
    @Operation(summary = "新建文章")
    public Result<ArticleDto> create(@Valid @RequestBody ArticleRequest request,
                                     @AuthenticationPrincipal AuthUser user) {
        return Result.ok(articleService.create(request, user.id()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('article:write')")
    @Operation(summary = "更新文章")
    public Result<ArticleDto> update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return Result.ok(articleService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('article:write')")
    @Operation(summary = "发布/下线")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        articleService.updateStatus(id, request.status());
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('article:write')")
    @Operation(summary = "逻辑删除文章")
    public Result<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return Result.ok();
    }
}
