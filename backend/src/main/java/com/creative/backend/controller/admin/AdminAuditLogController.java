package com.creative.backend.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.domain.SysAuditLog;
import com.creative.backend.mapper.SysAuditLogMapper;
import com.creative.backend.pojo.ResponseResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/audit-logs")
public class AdminAuditLogController {

    private final SysAuditLogMapper auditLogMapper;

    @GetMapping
    public ResponseResult<List<SysAuditLog>> listAuditLogs() {
        return ResponseResult.success(auditLogMapper.selectList(new LambdaQueryWrapper<SysAuditLog>()
                .orderByDesc(SysAuditLog::getId)
                .last("LIMIT 100")));
    }
}
