package com.iaib.tagarakendus.notification;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    List<NotificationEntity> findNotificationEntitiesByRecipient_UserId(Long recipientUserId, Sort sort);

    @Modifying
    @Query("UPDATE NotificationEntity n SET n.read = true WHERE n.notificationId IN :ids")
    void markNotificationsAsRead(@Param("ids") List<Long> ids);

    List<NotificationEntity> findNotificationEntitiesByRecipient_UserId(Long recipientUserId);
}
