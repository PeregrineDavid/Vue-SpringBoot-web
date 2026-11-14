package com.example.cms.security;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    private final JwtTokenProvider provider = new JwtTokenProvider("0123456789abcdef0123456789abcdef", 60);
    private final AuthUser user = new AuthUser(1L, "admin", "管理员", List.of("admin:access"));

    @Test
    void issuedTokenCanBeParsed() {
        String token = provider.createToken(user);
        assertThat(provider.parseUsername(token)).isEqualTo("admin");
        assertThat(provider.ttlSeconds()).isEqualTo(3600);
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = provider.createToken(user);
        assertThat(provider.parseUsername(token + "x")).isNull();
        assertThat(provider.parseUsername("not-a-token")).isNull();
    }

    @Test
    void shortSecretIsRejected() {
        assertThatThrownBy(() -> new JwtTokenProvider("too-short", 60))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("CMS_JWT_SECRET");
    }

    @Test
    void ttlLongerThanTwoHoursIsRejected() {
        assertThatThrownBy(() -> new JwtTokenProvider("0123456789abcdef0123456789abcdef", 121))
                .isInstanceOf(IllegalStateException.class);
    }
}
