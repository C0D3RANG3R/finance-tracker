package com.example.notification;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findTop50ByUserIdOrderByIdDesc(Long userId);

    // A redelivered event changes nothing
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO notifications (event_id, user_id, message)
            VALUES (:eventId, :userId, :message)
            ON CONFLICT (event_id) DO NOTHING
            """, nativeQuery = true)
    int insertIfNew(UUID eventId, Long userId, String message);

    @Transactional
    @Modifying
    @Query("update Notification n set n.readAt = coalesce(n.readAt, current_timestamp) "
            + "where n.id = :id and n.userId = :userId")
    int markRead(Long id, Long userId);
}
