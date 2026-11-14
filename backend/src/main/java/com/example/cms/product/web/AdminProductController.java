package com.example.cms.product.web;

import com.example.cms.common.PageResult;
import com.example.cms.common.Result;
import com.example.cms.common.dto.StatusRequest;
import com.example.cms.common.query.PageQuery;
import com.example.cms.product.dto.ProductDto;
import com.example.cms.product.dto.ProductRequest;
import com.example.cms.product.service.ProductService;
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
@RequestMapping("/api/v1/admin/products")
@Tag(name = "管理接口", description = "需要 JWT 与权限点")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('product:read')")
    @Operation(summary = "产品列表（含草稿）")
    public Result<PageResult<ProductDto>> list(@RequestParam(required = false) Integer page,
                                               @RequestParam(required = false) Integer size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String status,
                                               @RequestParam(required = false) String sort) {
        return Result.ok(productService.listAdmin(PageQuery.of(page, size), keyword, status, sort));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('product:read')")
    @Operation(summary = "产品详情")
    public Result<ProductDto> detail(@PathVariable Long id) {
        return Result.ok(productService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('product:write')")
    @Operation(summary = "新建产品")
    public Result<ProductDto> create(@Valid @RequestBody ProductRequest request,
                                     @AuthenticationPrincipal AuthUser user) {
        return Result.ok(productService.create(request, user.id()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('product:write')")
    @Operation(summary = "更新产品")
    public Result<ProductDto> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return Result.ok(productService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('product:write')")
    @Operation(summary = "上架/下架")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        productService.updateStatus(id, request.status());
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('product:write')")
    @Operation(summary = "逻辑删除产品")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.ok();
    }
}
