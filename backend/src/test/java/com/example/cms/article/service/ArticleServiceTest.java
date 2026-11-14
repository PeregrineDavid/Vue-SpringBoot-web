package com.example.cms.article.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.example.cms.article.dto.ArticleRequest;
import com.example.cms.article.entity.Article;
import com.example.cms.article.mapper.ArticleCategoryMapper;
import com.example.cms.article.mapper.ArticleMapper;
import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ArticleServiceTest {

    private final ArticleMapper articleMapper = mock(ArticleMapper.class);
    private final ArticleCategoryMapper categoryMapper = mock(ArticleCategoryMapper.class);
    private final ArticleService service = new ArticleService(articleMapper, categoryMapper);

    private ArticleRequest request(String slug) {
        return new ArticleRequest("标题", slug, null, null, null, null, "draft");
    }

    @Test
    void createRejectsDuplicatedSlug() {
        Article existing = new Article();
        existing.setId(9L);
        existing.setSlug("taken-slug");
        when(articleMapper.selectOne(any(Wrapper.class))).thenReturn(existing);

        assertThatThrownBy(() -> service.create(request("taken-slug"), 1L))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    BusinessException business = (BusinessException) ex;
                    assert business.errorCode() == ErrorCode.CONFLICT;
                });
    }

    @Test
    void updateRejectsUnknownArticle() {
        when(articleMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> service.update(99L, request("any")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("文章不存在");
    }

    @Test
    void deleteRejectsUnknownArticle() {
        when(articleMapper.selectById(123L)).thenReturn(null);

        assertThatThrownBy(() -> service.delete(123L))
                .isInstanceOf(BusinessException.class);
    }
}
