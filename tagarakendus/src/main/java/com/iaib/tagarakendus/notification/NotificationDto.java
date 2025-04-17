package com.iaib.tagarakendus.notification;

import java.time.LocalDateTime;

public record NotificationDto(Long notificationId,
                              Long recipientId,         // User who should receive the notification
                              Long budgetId,          // Related budget (optional)
                              Long actionUserId,          // user who did something
                              String type,   // string (BUDGET_UPDATED, TRANSACTION_ADDED, etc.)
                              boolean read,            // Whether user has seen/read it
                              LocalDateTime createdAt// When notification was generated) {

) {
}
