package com.creative.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.creative.backend.domain.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
