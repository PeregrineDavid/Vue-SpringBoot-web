package com.example.cms.config;

import com.example.cms.common.Permissions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 首次启动时创建单一管理员（手册 §6.4：管理员账号不写死在 SQL 里）。
 * 仅在 cms.bootstrap.admin.enabled=true 时执行，默认关闭。
 * 账号口令分别来自 CMS_ADMIN_USERNAME / CMS_ADMIN_PASSWORD。
 */
@Component
@ConditionalOnProperty(prefix = "cms.bootstrap.admin", name = "enabled", havingValue = "true")
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public AdminBootstrap(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        String username = System.getenv().getOrDefault("CMS_ADMIN_USERNAME", "admin");
        String password = System.getenv("CMS_ADMIN_PASSWORD");
        if (password == null || password.isBlank()) {
            log.warn("CMS_ADMIN_PASSWORD 未设置，跳过管理员初始化");
            return;
        }

        for (String code : Permissions.ALL) {
            jdbcTemplate.update(
                    "INSERT IGNORE INTO sys_permission (permission_code, permission_name, module) VALUES (?, ?, ?)",
                    code, code, code.split(":")[0]);
        }
        jdbcTemplate.update(
                "INSERT IGNORE INTO sys_role (role_code, role_name, description) VALUES ('ADMIN', '管理员', '单一管理员角色')");

        Long roleId = jdbcTemplate.queryForObject(
                "SELECT id FROM sys_role WHERE role_code = 'ADMIN' AND deleted = 0", Long.class);
        List<Long> permissionIds = jdbcTemplate.queryForList(
                "SELECT id FROM sys_permission WHERE deleted = 0", Long.class);
        for (Long permissionId : permissionIds) {
            jdbcTemplate.update(
                    "INSERT IGNORE INTO sys_role_permission (role_id, permission_id) VALUES (?, ?)",
                    roleId, permissionId);
        }

        Integer exists = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user WHERE username = ? AND deleted = 0", Integer.class, username);
        if (exists != null && exists > 0) {
            log.info("管理员 {} 已存在，跳过创建", username);
            return;
        }

        jdbcTemplate.update(
                "INSERT INTO sys_user (username, password_hash, nickname, status) VALUES (?, ?, ?, 'enabled')",
                username, passwordEncoder.encode(password), username);
        Long userId = jdbcTemplate.queryForObject(
                "SELECT id FROM sys_user WHERE username = ? AND deleted = 0", Long.class, username);
        jdbcTemplate.update("INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES (?, ?)", userId, roleId);
        log.info("已创建管理员账号 {}（id={}）", username, userId);
    }
}
