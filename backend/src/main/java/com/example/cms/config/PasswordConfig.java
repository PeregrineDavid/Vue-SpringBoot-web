package com.example.cms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码编码器单独成类：SecurityConfig 依赖 JwtAuthenticationFilter，
 * 而过滤器链又会用到 UserAuthService -> PasswordEncoder，放在同一个类里会形成循环依赖。
 */
@Configuration
public class PasswordConfig {

    /**
     * 手册 §6.4：密码只存 BCrypt，cost=10。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
