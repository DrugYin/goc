package com.creative.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.creative.backend.domain.SysAuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysAuditLogMapper extends BaseMapper<SysAuditLog> {
}
