package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
