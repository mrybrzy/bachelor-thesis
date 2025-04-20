package com.iaib.tagarakendus.notification;

import java.time.LocalDateTime;

public record NotificationDto(Long notificationId,
                              String recipientEmail,
                              Long budgetId,
                              String actionUserEmail,
                              String message,
                              boolean read,
                              LocalDateTime createdAt

) {
}
