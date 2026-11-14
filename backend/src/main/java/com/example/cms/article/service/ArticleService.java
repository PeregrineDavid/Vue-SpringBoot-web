package com.example.cms.article.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.cms.article.dto.ArticleDto;
import com.example.cms.article.dto.ArticleRequest;
import com.example.cms.article.entity.Article;
import com.example.cms.article.entity.ArticleCategory;
import com.example.cms.article.mapper.ArticleCategoryMapper;
import com.example.cms.article.mapper.ArticleMapper;
import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;
import com.example.cms.common.PageResult;
import com.example.cms.common.SlugUtils;
import com.example.cms.common.query.PageQuery;
import com.example.cms.common.query.SortWhitelist;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ArticleService {

    private static final String PUBLISHED = "published";

    private final ArticleMapper articleMapper;
    private final ArticleCategoryMapper categoryMapper;

    public ArticleService(ArticleMapper articleMapper, ArticleCategoryMapper categoryMapper) {
        this.articleMapper = articleMapper;
        this.categoryMapper = categoryMapper;
    }

    // ---------------- 公开 ----------------

    public PageResult<ArticleDto> listPublic(PageQuery pageQuery, String categorySlug, String keyword, String sort) {
        LambdaQueryWrapper<Article> query = Wrappers.<Article>lambdaQuery().eq(Article::getStatus, PUBLISHED);
        if (categorySlug != null && !categorySlug.isBlank()) {
            ArticleCategory category = categoryMapper.selectOne(
                    Wrappers.<ArticleCategory>lambdaQuery().eq(ArticleCategory::getSlug, categorySlug));
            if (category == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
            }
            query.eq(Article::getCategoryId, category.getId());
        }
        if (keyword != null && !keyword.isBlank()) {
            query.and(w -> w.like(Article::getTitle, keyword).or().like(Article::getSummary, keyword));
        }
        query.last("ORDER BY " + SortWhitelist.toOrderBy(sort, "publishedAt,desc"));
        Page<Article> page = articleMapper.selectPage(new Page<>(pageQuery.page(), pageQuery.size()), query);
        return new PageResult<>(page.getRecords().stream().map(ArticleDto::summary).toList(),
                page.getTotal(), pageQuery.page(), pageQuery.size());
    }

    public ArticleDto getPublicBySlug(String slug) {
        Article article = articleMapper.selectOne(Wrappers.<Article>lambdaQuery()
                .eq(Article::getSlug, slug).eq(Article::getStatus, PUBLISHED));
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在或未发布");
        }
        return ArticleDto.from(article);
    }

    // ---------------- 管理 ----------------

    public PageResult<ArticleDto> listAdmin(PageQuery pageQuery, String keyword, String status, String sort) {
        LambdaQueryWrapper<Article> query = Wrappers.lambdaQuery();
        if (status != null && !status.isBlank()) {
            query.eq(Article::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            query.like(Article::getTitle, keyword);
        }
        query.last("ORDER BY " + SortWhitelist.toOrderBy(sort, "createdAt,desc"));
        Page<Article> page = articleMapper.selectPage(new Page<>(pageQuery.page(), pageQuery.size()), query);
        return new PageResult<>(page.getRecords().stream().map(ArticleDto::summary).toList(),
                page.getTotal(), pageQuery.page(), pageQuery.size());
    }

    public ArticleDto getById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        return ArticleDto.from(article);
    }

    @Transactional
    public ArticleDto create(ArticleRequest request, Long operatorId) {
        String slug = resolveSlug(request.slug(), request.title(), null);
        Article article = new Article();
        apply(article, request, slug);
        article.setViewCount(0L);
        article.setCreatedBy(operatorId);
        if (PUBLISHED.equals(article.getStatus())) {
            article.setPublishedAt(LocalDateTime.now(java.time.ZoneOffset.UTC));
        }
        articleMapper.insert(article);
        return ArticleDto.from(article);
    }

    @Transactional
    public ArticleDto update(Long id, ArticleRequest request) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        String slug = resolveSlug(request.slug(), request.title(), id);
        apply(article, request, slug);
        if (PUBLISHED.equals(article.getStatus()) && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now(java.time.ZoneOffset.UTC));
        }
        articleMapper.updateById(article);
        return ArticleDto.from(article);
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        article.setStatus(status);
        if (PUBLISHED.equals(status) && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now(java.time.ZoneOffset.UTC));
        }
        articleMapper.updateById(article);
    }

    @Transactional
    public void delete(Long id) {
        if (articleMapper.selectById(id) == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        articleMapper.deleteById(id);
    }

    // ---------------- 内部 ----------------

    private void apply(Article article, ArticleRequest request, String slug) {
        article.setTitle(request.title());
        article.setSlug(slug);
        article.setSummary(request.summary());
        article.setContent(request.content());
        article.setCoverUrl(request.coverUrl());
        article.setCategoryId(request.categoryId());
        article.setStatus(request.status() == null ? "draft" : request.status());
    }

    /**
     * slug 唯一：新建必生成；更新时只有显式传入且与原值不同才改（手册 §7.2 提示手动修改有外链风险）。
     */
    private String resolveSlug(String requested, String title, Long selfId) {
        String slug = (requested == null || requested.isBlank()) ? null : requested.trim();
        if (slug == null) {
            if (selfId != null) {
                return articleMapper.selectById(selfId).getSlug();
            }
            slug = SlugUtils.fromTitle(title);
        }
        if (!SlugUtils.isValid(slug)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "slug 只能包含小写字母、数字和连字符");
        }
        Article existing = articleMapper.selectOne(Wrappers.<Article>lambdaQuery().eq(Article::getSlug, slug));
        if (existing != null && !existing.getId().equals(selfId)) {
            throw new BusinessException(ErrorCode.CONFLICT, "slug 已被占用：" + slug);
        }
        return slug;
    }
}
