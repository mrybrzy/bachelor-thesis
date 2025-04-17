package com.iaib.tagarakendus.notification;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.user.UserDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record NotificationDto(Long notificationId,
                              UserDto recipient,
                              BudgetDto budget,
                              UserDto actionUser,
                              String type,
                              BigDecimal amount,
                              UserDto user,
                              boolean read,
                              LocalDateTime createdAt

) {
}
