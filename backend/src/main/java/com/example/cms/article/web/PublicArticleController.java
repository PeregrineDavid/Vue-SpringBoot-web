package com.example.cms.article.web;

import com.example.cms.article.dto.ArticleDto;
import com.example.cms.article.service.ArticleService;
import com.example.cms.common.PageResult;
import com.example.cms.common.Result;
import com.example.cms.common.query.PageQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/articles")
@Tag(name = "公开接口", description = "无需认证的公开接口")
public class PublicArticleController {

    private final ArticleService articleService;

    public PublicArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    @Operation(summary = "文章列表（仅已发布）")
    public Result<PageResult<ArticleDto>> list(@RequestParam(required = false) Integer page,
                                               @RequestParam(required = false) Integer size,
                                               @RequestParam(required = false) String category,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String sort) {
        return Result.ok(articleService.listPublic(PageQuery.of(page, size), category, keyword, sort));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "文章详情（仅已发布）")
    public Result<ArticleDto> detail(@PathVariable String slug) {
        return Result.ok(articleService.getPublicBySlug(slug));
    }
}
