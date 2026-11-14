package com.example.cms.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;
import com.example.cms.common.PageResult;
import com.example.cms.common.SlugUtils;
import com.example.cms.common.query.PageQuery;
import com.example.cms.common.query.SortWhitelist;
import com.example.cms.product.dto.ProductDto;
import com.example.cms.product.dto.ProductRequest;
import com.example.cms.product.entity.Product;
import com.example.cms.product.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ProductService {

    private static final String PUBLISHED = "published";

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public PageResult<ProductDto> listPublic(PageQuery pageQuery, Long categoryId, String keyword, String sort) {
        LambdaQueryWrapper<Product> query = Wrappers.<Product>lambdaQuery().eq(Product::getStatus, PUBLISHED);
        if (categoryId != null) {
            query.eq(Product::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isBlank()) {
            query.and(w -> w.like(Product::getName, keyword).or().like(Product::getSummary, keyword));
        }
        query.last("ORDER BY " + SortWhitelist.toOrderBy(sort, "sortOrder,asc"));
        Page<Product> page = productMapper.selectPage(new Page<>(pageQuery.page(), pageQuery.size()), query);
        return new PageResult<>(page.getRecords().stream().map(ProductDto::summary).toList(),
                page.getTotal(), pageQuery.page(), pageQuery.size());
    }

    public ProductDto getPublicBySlug(String slug) {
        Product product = productMapper.selectOne(Wrappers.<Product>lambdaQuery()
                .eq(Product::getSlug, slug).eq(Product::getStatus, PUBLISHED));
        if (product == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "产品或未上架");
        }
        return ProductDto.from(product);
    }

    public PageResult<ProductDto> listAdmin(PageQuery pageQuery, String keyword, String status, String sort) {
        LambdaQueryWrapper<Product> query = Wrappers.lambdaQuery();
        if (status != null && !status.isBlank()) {
            query.eq(Product::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            query.like(Product::getName, keyword);
        }
        query.last("ORDER BY " + SortWhitelist.toOrderBy(sort, "createdAt,desc"));
        Page<Product> page = productMapper.selectPage(new Page<>(pageQuery.page(), pageQuery.size()), query);
        return new PageResult<>(page.getRecords().stream().map(ProductDto::summary).toList(),
                page.getTotal(), pageQuery.page(), pageQuery.size());
    }

    public ProductDto getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "产品不存在");
        }
        return ProductDto.from(product);
    }

    @Transactional
    public ProductDto create(ProductRequest request, Long operatorId) {
        String slug = resolveSlug(request.slug(), request.name(), null);
        Product product = new Product();
        apply(product, request, slug);
        product.setCreatedBy(operatorId);
        if (PUBLISHED.equals(product.getStatus())) {
            product.setPublishedAt(LocalDateTime.now(java.time.ZoneOffset.UTC));
        }
        productMapper.insert(product);
        return ProductDto.from(product);
    }

    @Transactional
    public ProductDto update(Long id, ProductRequest request) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "产品不存在");
        }
        apply(product, request, resolveSlug(request.slug(), request.name(), id));
        if (PUBLISHED.equals(product.getStatus()) && product.getPublishedAt() == null) {
            product.setPublishedAt(LocalDateTime.now(java.time.ZoneOffset.UTC));
        }
        productMapper.updateById(product);
        return ProductDto.from(product);
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "产品不存在");
        }
        product.setStatus(status);
        if (PUBLISHED.equals(status) && product.getPublishedAt() == null) {
            product.setPublishedAt(LocalDateTime.now(java.time.ZoneOffset.UTC));
        }
        productMapper.updateById(product);
    }

    @Transactional
    public void delete(Long id) {
        if (productMapper.selectById(id) == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "产品不存在");
        }
        productMapper.deleteById(id);
    }

    private void apply(Product product, ProductRequest request, String slug) {
        product.setName(request.name());
        product.setSlug(slug);
        product.setSummary(request.summary());
        product.setContent(request.content());
        product.setCoverUrl(request.coverUrl());
        product.setCategoryId(request.categoryId());
        product.setPriceDisplay(request.priceDisplay());
        product.setStatus(request.status() == null ? "draft" : request.status());
        product.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
    }

    private String resolveSlug(String requested, String name, Long selfId) {
        String slug = (requested == null || requested.isBlank()) ? null : requested.trim();
        if (slug == null) {
            if (selfId != null) {
                return productMapper.selectById(selfId).getSlug();
            }
            slug = SlugUtils.fromTitle(name);
        }
        if (!SlugUtils.isValid(slug)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "slug 只能包含小写字母、数字和连字符");
        }
        Product existing = productMapper.selectOne(Wrappers.<Product>lambdaQuery().eq(Product::getSlug, slug));
        if (existing != null && !existing.getId().equals(selfId)) {
            throw new BusinessException(ErrorCode.CONFLICT, "slug 已被占用：" + slug);
        }
        return slug;
    }
}
