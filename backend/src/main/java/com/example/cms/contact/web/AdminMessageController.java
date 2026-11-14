package com.example.cms.contact.web;

import com.example.cms.common.PageResult;
import com.example.cms.common.Result;
import com.example.cms.common.query.PageQuery;
import com.example.cms.contact.dto.ContactMessageDto;
import com.example.cms.contact.service.ContactService;
import com.example.cms.security.AuthUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/messages")
@Tag(name = "管理接口", description = "需要 JWT 与权限点")
public class AdminMessageController {

    private final ContactService contactService;

    public AdminMessageController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('message:read')")
    @Operation(summary = "留言列表（邮箱/电话已脱敏）")
    public Result<PageResult<ContactMessageDto>> list(@RequestParam(required = false) Integer page,
                                                      @RequestParam(required = false) Integer size,
                                                      @RequestParam(required = false) String status,
                                                      @RequestParam(required = false) String sort) {
        return Result.ok(contactService.list(PageQuery.of(page, size), status, sort));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('message:read')")
    @Operation(summary = "留言详情（同样脱敏）")
    public Result<ContactMessageDto> detail(@PathVariable Long id) {
        return Result.ok(contactService.get(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('message:write')")
    @Operation(summary = "标记已处理")
    public Result<Void> markHandled(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        contactService.markHandled(id, user.id());
        return Result.ok();
    }
}
