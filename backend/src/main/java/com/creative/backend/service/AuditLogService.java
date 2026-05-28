package com.creative.backend.service;

public interface AuditLogService {

    void record(Long actorUserId, String action, String targetType, String targetId, String detail);
}
