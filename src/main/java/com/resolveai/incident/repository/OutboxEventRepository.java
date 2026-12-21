package com.resolveai.incident.repository;

import com.resolveai.incident.entity.OutboxEvent;
import com.resolveai.incident.enums.OutboxStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT event
            FROM OutboxEvent event
            WHERE event.status IN :statuses
              AND (
                    event.nextAttemptAt IS NULL
                    OR event.nextAttemptAt <= :now
                  )
            ORDER BY event.createdAt
            """)
    List<OutboxEvent> findEventsForPublishing(
            @Param("statuses")
            List<OutboxStatus> statuses,

            @Param("now")
            LocalDateTime now,

            Pageable pageable
    );
}