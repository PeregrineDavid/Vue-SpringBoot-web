package com.example.cms.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

/**
 * 认证主体，只携带鉴权必需信息，不含密码哈希。
 */
public record AuthUser(Long id, String username, String nickname, List<String> permissions) {

    public List<GrantedAuthority> authorities() {
        return permissions.stream().map(SimpleGrantedAuthority::new).map(GrantedAuthority.class::cast).toList();
    }
}
