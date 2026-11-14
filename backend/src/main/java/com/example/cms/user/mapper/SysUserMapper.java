package com.example.cms.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.cms.user.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 单一管理员角色：权限点通过 user -> user_role -> role_permission -> permission 取出。
     * 完整 RBAC 管理界面为 P1，这里只做读路径。
     */
    @Select("""
            SELECT DISTINCT p.permission_code
            FROM sys_user u
            JOIN sys_user_role ur ON ur.user_id = u.id
            JOIN sys_role_permission rp ON rp.role_id = ur.role_id
            JOIN sys_permission p ON p.id = rp.permission_id
            WHERE u.username = #{username} AND u.deleted = 0
            """)
    List<String> findPermissions(@Param("username") String username);
}
