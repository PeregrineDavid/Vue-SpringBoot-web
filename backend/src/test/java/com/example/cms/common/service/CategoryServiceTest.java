package com.example.cms.common.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.example.cms.article.entity.ArticleCategory;
import com.example.cms.article.mapper.ArticleCategoryMapper;
import com.example.cms.article.mapper.ArticleMapper;
import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;
import com.example.cms.product.mapper.ProductCategoryMapper;
import com.example.cms.product.mapper.ProductMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CategoryServiceTest {

    private final ArticleCategoryMapper articleCategoryMapper = mock(ArticleCategoryMapper.class);
    private final ProductCategoryMapper productCategoryMapper = mock(ProductCategoryMapper.class);
    private final ArticleMapper articleMapper = mock(ArticleMapper.class);
    private final ProductMapper productMapper = mock(ProductMapper.class);
    private final CategoryService service = new CategoryService(
            articleCategoryMapper, productCategoryMapper, articleMapper, productMapper);

    @Test
    void deleteRejectsCategoryStillInUse() {
        ArticleCategory category = new ArticleCategory();
        category.setId(5L);
        when(articleCategoryMapper.selectById(5L)).thenReturn(category);
        when(articleMapper.selectCount(any(Wrapper.class))).thenReturn(3L);

        assertThatThrownBy(() -> service.delete("article", 5L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("仍有 3 篇文章")
                .satisfies(ex -> {
                    BusinessException business = (BusinessException) ex;
                    assert business.errorCode() == ErrorCode.CONFLICT;
                });
    }

    @Test
    void deleteRejectsUnknownCategory() {
        when(articleCategoryMapper.selectById(7L)).thenReturn(null);

        assertThatThrownBy(() -> service.delete("article", 7L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("分类不存在");
    }

    @Test
    void rejectsInvalidType() {
        assertThatThrownBy(() -> service.list("video"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("type");
    }
}
