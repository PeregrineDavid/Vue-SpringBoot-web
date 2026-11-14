package com.example.cms.product.web;

import com.example.cms.common.PageResult;
import com.example.cms.common.Result;
import com.example.cms.common.query.PageQuery;
import com.example.cms.product.dto.ProductDto;
import com.example.cms.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/products")
@Tag(name = "公开接口", description = "无需认证的公开接口")
public class PublicProductController {

    private final ProductService productService;

    public PublicProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "产品列表（仅已上架）")
    public Result<PageResult<ProductDto>> list(@RequestParam(required = false) Integer page,
                                               @RequestParam(required = false) Integer size,
                                               @RequestParam(required = false) Long categoryId,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String sort) {
        return Result.ok(productService.listPublic(PageQuery.of(page, size), categoryId, keyword, sort));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "产品详情（仅已上架）")
    public Result<ProductDto> detail(@PathVariable String slug) {
        return Result.ok(productService.getPublicBySlug(slug));
    }
}
