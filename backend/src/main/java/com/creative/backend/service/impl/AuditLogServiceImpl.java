package com.creative.backend.service.impl;

import com.creative.backend.domain.SysAuditLog;
import com.creative.backend.mapper.SysAuditLogMapper;
import com.creative.backend.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final SysAuditLogMapper auditLogMapper;

    @Override
    public void record(Long actorUserId, String action, String targetType, String targetId, String detail) {
        SysAuditLog log = new SysAuditLog();
        log.setActorUserId(actorUserId);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        auditLogMapper.insert(log);
    }
}
