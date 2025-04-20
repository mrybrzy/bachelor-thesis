package com.iaib.tagarakendus.notification;

import com.iaib.tagarakendus.budget.BudgetDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record NotificationDto(Long notificationId,
                              String recipientEmail,
                              BudgetDto budget,
                              String actionUserEmail,
                              String type,
                              BigDecimal amount,
                              String userEmail,
                              boolean read,
                              LocalDateTime createdAt

) {
}
