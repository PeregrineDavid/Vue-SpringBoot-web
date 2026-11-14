package com.example.cms.common.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.cms.article.entity.Article;
import com.example.cms.article.entity.ArticleCategory;
import com.example.cms.article.mapper.ArticleCategoryMapper;
import com.example.cms.article.mapper.ArticleMapper;
import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;
import com.example.cms.common.SlugUtils;
import com.example.cms.common.dto.CategoryDto;
import com.example.cms.common.dto.CategoryRequest;
import com.example.cms.product.entity.Product;
import com.example.cms.product.entity.ProductCategory;
import com.example.cms.product.mapper.ProductCategoryMapper;
import com.example.cms.product.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类服务：文章分类与产品分类是两张表，通过 type 分流（手册 §7.3 用 type 参数区分）。
 */
@Service
public class CategoryService {

    public static final String TYPE_ARTICLE = "article";
    public static final String TYPE_PRODUCT = "product";

    private final ArticleCategoryMapper articleCategoryMapper;
    private final ProductCategoryMapper productCategoryMapper;
    private final ArticleMapper articleMapper;
    private final ProductMapper productMapper;

    public CategoryService(ArticleCategoryMapper articleCategoryMapper, ProductCategoryMapper productCategoryMapper,
                           ArticleMapper articleMapper, ProductMapper productMapper) {
        this.articleCategoryMapper = articleCategoryMapper;
        this.productCategoryMapper = productCategoryMapper;
        this.articleMapper = articleMapper;
        this.productMapper = productMapper;
    }

    public List<CategoryDto> list(String type) {
        String t = normalizeType(type);
        if (TYPE_ARTICLE.equals(t)) {
            return articleCategoryMapper.selectList(Wrappers.<ArticleCategory>lambdaQuery()
                            .orderByAsc(ArticleCategory::getSortOrder))
                    .stream().map(c -> new CategoryDto(c.getId(), c.getName(), c.getSlug(), c.getSortOrder(), t))
                    .toList();
        }
        return productCategoryMapper.selectList(Wrappers.<ProductCategory>lambdaQuery()
                        .orderByAsc(ProductCategory::getSortOrder))
                .stream().map(c -> new CategoryDto(c.getId(), c.getName(), c.getSlug(), c.getSortOrder(), t))
                .toList();
    }

    @Transactional
    public CategoryDto create(String type, CategoryRequest request) {
        String t = normalizeType(type);
        String slug = (request.slug() == null || request.slug().isBlank())
                ? SlugUtils.fromTitle(request.name()) : request.slug().trim();
        if (!SlugUtils.isValid(slug)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "slug 只能包含小写字母、数字和连字符");
        }
        int sortOrder = request.sortOrder() == null ? 0 : request.sortOrder();
        if (TYPE_ARTICLE.equals(t)) {
            if (articleCategoryMapper.selectOne(Wrappers.<ArticleCategory>lambdaQuery()
                    .eq(ArticleCategory::getSlug, slug)) != null) {
                throw new BusinessException(ErrorCode.CONFLICT, "分类 slug 已被占用：" + slug);
            }
            ArticleCategory category = new ArticleCategory();
            category.setName(request.name());
            category.setSlug(slug);
            category.setSortOrder(sortOrder);
            articleCategoryMapper.insert(category);
            return new CategoryDto(category.getId(), category.getName(), slug, sortOrder, t);
        }
        if (productCategoryMapper.selectOne(Wrappers.<ProductCategory>lambdaQuery()
                .eq(ProductCategory::getSlug, slug)) != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "分类 slug 已被占用：" + slug);
        }
        ProductCategory category = new ProductCategory();
        category.setName(request.name());
        category.setSlug(slug);
        category.setSortOrder(sortOrder);
        productCategoryMapper.insert(category);
        return new CategoryDto(category.getId(), category.getName(), slug, sortOrder, t);
    }

    @Transactional
    public CategoryDto update(String type, Long id, CategoryRequest request) {
        String t = normalizeType(type);
        String slug = (request.slug() == null || request.slug().isBlank()) ? null : request.slug().trim();
        int sortOrder = request.sortOrder() == null ? 0 : request.sortOrder();
        if (TYPE_ARTICLE.equals(t)) {
            ArticleCategory category = articleCategoryMapper.selectById(id);
            if (category == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
            }
            if (slug != null) {
                ArticleCategory other = articleCategoryMapper.selectOne(
                        Wrappers.<ArticleCategory>lambdaQuery().eq(ArticleCategory::getSlug, slug));
                if (other != null && !other.getId().equals(id)) {
                    throw new BusinessException(ErrorCode.CONFLICT, "分类 slug 已被占用：" + slug);
                }
                category.setSlug(slug);
            }
            category.setName(request.name());
            category.setSortOrder(sortOrder);
            articleCategoryMapper.updateById(category);
            return new CategoryDto(category.getId(), category.getName(), category.getSlug(), sortOrder, t);
        }
        ProductCategory category = productCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        if (slug != null) {
            ProductCategory other = productCategoryMapper.selectOne(
                    Wrappers.<ProductCategory>lambdaQuery().eq(ProductCategory::getSlug, slug));
            if (other != null && !other.getId().equals(id)) {
                throw new BusinessException(ErrorCode.CONFLICT, "分类 slug 已被占用：" + slug);
            }
            category.setSlug(slug);
        }
        category.setName(request.name());
        category.setSortOrder(sortOrder);
        productCategoryMapper.updateById(category);
        return new CategoryDto(category.getId(), category.getName(), category.getSlug(), sortOrder, t);
    }

    /**
     * 删除前检查是否仍被引用（手册 §6.1 明确要求测试这个边界）。
     */
    @Transactional
    public void delete(String type, Long id) {
        String t = normalizeType(type);
        if (TYPE_ARTICLE.equals(t)) {
            if (articleCategoryMapper.selectById(id) == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
            }
            Long used = articleMapper.selectCount(Wrappers.<Article>lambdaQuery().eq(Article::getCategoryId, id));
            if (used != null && used > 0) {
                throw new BusinessException(ErrorCode.CONFLICT, "该分类下仍有 " + used + " 篇文章，不能删除");
            }
            articleCategoryMapper.deleteById(id);
            return;
        }
        if (productCategoryMapper.selectById(id) == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        Long used = productMapper.selectCount(Wrappers.<Product>lambdaQuery().eq(Product::getCategoryId, id));
        if (used != null && used > 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "该分类下仍有 " + used + " 个产品，不能删除");
        }
        productCategoryMapper.deleteById(id);
    }

    private String normalizeType(String type) {
        if (TYPE_ARTICLE.equals(type) || TYPE_PRODUCT.equals(type)) {
            return type;
        }
        throw new BusinessException(ErrorCode.BAD_REQUEST, "type 只能是 article 或 product");
    }
}
