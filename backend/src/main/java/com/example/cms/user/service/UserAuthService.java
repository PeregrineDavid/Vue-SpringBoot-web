package com.example.cms.user.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;
import com.example.cms.security.AuthUser;
import com.example.cms.user.entity.SysUser;
import com.example.cms.user.mapper.SysUserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserAuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserAuthService(SysUserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 账号或密码错误统一抛同一句提示，避免枚举账号（手册 §7.4）。
     */
    public AuthUser authenticate(String username, String rawPassword) {
        SysUser user = userMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        if (user == null || !"enabled".equals(user.getStatus())
                || !passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "账号或密码错误");
        }
        userMapper.update(null, Wrappers.<SysUser>lambdaUpdate()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getLastLoginAt, LocalDateTime.now(java.time.ZoneOffset.UTC)));
        List<String> permissions = userMapper.findPermissions(username);
        return new AuthUser(user.getId(), user.getUsername(), user.getNickname(), permissions);
    }

    public Optional<AuthUser> findByUsername(String username) {
        SysUser user = userMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        if (user == null || !"enabled".equals(user.getStatus())) {
            return Optional.empty();
        }
        return Optional.of(new AuthUser(user.getId(), user.getUsername(), user.getNickname(),
                userMapper.findPermissions(username)));
    }
}
