package com.loyaltyplatform.repository;

import com.loyaltyplatform.entity.AuditLog;
import com.loyaltyplatform.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByUserId(Long userId, Pageable pageable);

    Page<AuditLog> findByAction(AuditAction action, Pageable pageable);

    @Query(value = "SELECT al FROM AuditLog al WHERE " +
                   "(:userId IS NULL OR al.user.id = :userId) AND " +
                   "(:action IS NULL OR al.action = :action) AND " +
                   "(:fromDate IS NULL OR al.createdAt >= :fromDate) AND " +
                   "(:toDate IS NULL OR al.createdAt <= :toDate)",
           countQuery = "SELECT count(al) FROM AuditLog al WHERE " +
                        "(:userId IS NULL OR al.user.id = :userId) AND " +
                        "(:action IS NULL OR al.action = :action) AND " +
                        "(:fromDate IS NULL OR al.createdAt >= :fromDate) AND " +
                        "(:toDate IS NULL OR al.createdAt <= :toDate)")
    Page<AuditLog> searchAuditLogs(
            @Param("userId") Long userId,
            @Param("action") AuditAction action,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable);
}
