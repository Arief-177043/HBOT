package com.intellibed.service;

import com.intellibed.entity.AuditLog;
import com.intellibed.enums.AuditAction;
import com.intellibed.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.Deque;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final Deque<AuditLog> recentLogs = new ArrayDeque<>(100);

    @Transactional
    public void log(AuditAction action, String entityType, java.util.UUID entityId,
                    String username, String description, String oldValue, String newValue) {
        AuditLog log = AuditLog.builder()
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .username(username)
                .description(description)
                .oldValue(oldValue)
                .newValue(newValue)
                .build();
        auditLogRepository.save(log);
        synchronized (recentLogs) {
            if (recentLogs.size() >= 100) {
                recentLogs.removeFirst();
            }
            recentLogs.addLast(log);
        }
    }

    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Deque<AuditLog> getRecentLogs() {
        synchronized (recentLogs) {
            return new ArrayDeque<>(recentLogs);
        }
    }
}
