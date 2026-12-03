package com.brlinhares.carcassgrading.service;

import com.brlinhares.carcassgrading.model.AuditAction;
import com.brlinhares.carcassgrading.model.AuditLog;
import com.brlinhares.carcassgrading.model.User;
import com.brlinhares.carcassgrading.repository.AuditLogRepository;
import com.brlinhares.carcassgrading.repository.UserRepository;
import com.brlinhares.carcassgrading.security.JwtService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

/** Audit trail (RF22): who changed what, when, with the previous and the new value as JSON. */
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogs;
    private final UserRepository users;
    private final ObjectMapper objectMapper;

    public void record(String entity, Long entityId, AuditAction action, Object oldValue, Object newValue) {
        AuditLog log = new AuditLog();
        log.setUser(currentUser());
        log.setEntity(entity);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setOldValue(toJson(oldValue));
        log.setNewValue(toJson(newValue));
        log.setOccurredAt(OffsetDateTime.now());
        auditLogs.save(log);
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            Number id = jwt.getClaim(JwtService.USER_ID_CLAIM);
            return id == null ? null : users.getReferenceById(id.longValue());
        }
        return null;
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
    }
}
