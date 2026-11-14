package com.example.cms.auth.dto;

import com.example.cms.security.AuthUser;

import java.util.List;

public record UserDto(Long id, String username, String nickname, List<String> permissions) {

    public static UserDto from(AuthUser user) {
        return new UserDto(user.id(), user.username(), user.nickname(), user.permissions());
    }
}
