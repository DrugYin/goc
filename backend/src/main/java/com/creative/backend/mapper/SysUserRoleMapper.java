package com.creative.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.creative.backend.domain.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    @Select("""
            SELECT COUNT(DISTINCT u.id) FROM sys_user u
            JOIN sys_user_role ur ON u.id = ur.user_id
            JOIN sys_role r ON ur.role_id = r.id
            WHERE u.status = 1 AND r.code = #{roleCode}
            """)
    long countEnabledUsersWithRole(String roleCode);
}
