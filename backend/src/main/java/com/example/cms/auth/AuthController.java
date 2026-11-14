package com.example.cms.auth;

import com.example.cms.auth.dto.LoginRequest;
import com.example.cms.auth.dto.LoginResponse;
import com.example.cms.auth.dto.UserDto;
import com.example.cms.auth.service.LoginAttemptService;
import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;
import com.example.cms.common.Result;
import com.example.cms.security.AuthUser;
import com.example.cms.security.JwtTokenProvider;
import com.example.cms.user.service.UserAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口（手册 §7.3）。登出无服务端状态：客户端丢弃令牌即可（§7.1）。
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "认证", description = "登录、当前用户、登出")
public class AuthController {

    private final UserAuthService userAuthService;
    private final JwtTokenProvider tokenProvider;
    private final LoginAttemptService loginAttemptService;

    public AuthController(UserAuthService userAuthService, JwtTokenProvider tokenProvider,
                          LoginAttemptService loginAttemptService) {
        this.userAuthService = userAuthService;
        this.tokenProvider = tokenProvider;
        this.loginAttemptService = loginAttemptService;
    }

    @PostMapping("/login")
    @Operation(summary = "登录，返回 JWT")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        if (loginAttemptService.isLocked(request.username())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "账号或密码错误");
        }
        try {
            AuthUser user = userAuthService.authenticate(request.username(), request.password());
            loginAttemptService.onSuccess(request.username());
            String token = tokenProvider.createToken(user);
            return Result.ok(new LoginResponse(token, "Bearer", tokenProvider.ttlSeconds(), UserDto.from(user)));
        } catch (BusinessException ex) {
            loginAttemptService.onFailure(request.username());
            throw ex;
        }
    }

    @GetMapping("/me")
    @Operation(summary = "当前登录用户与权限列表")
    public Result<UserDto> me(@AuthenticationPrincipal AuthUser user) {
        return Result.ok(UserDto.from(user));
    }

    @PostMapping("/logout")
    @Operation(summary = "登出（客户端丢弃令牌，服务端无状态）")
    public Result<Void> logout() {
        return Result.ok();
    }
}
