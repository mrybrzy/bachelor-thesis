package com.iaib.tagarakendus.notification;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetMapper;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserMapper;
import com.iaib.tagarakendus.user.UserService;
import com.iaib.tagarakendus.user_budget_access.UserBudgetAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserBudgetAccessService userBudgetAccessService;
    private final UserMapper userMapper;
    private final BudgetMapper budgetMapper;
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserService userService;
    private final NotificationMapper notificationMapper;

    public void sendRealTimeNotification(UserDto actionUser, BudgetDto budgetDto, String type, BigDecimal amount, UserDto userDto) {
        List<UserEntity> usersWithAccessToBudget = userBudgetAccessService.getUserEntitiesWIthAccessToBudgetByBudgetId(budgetDto.budgetId());

        if (usersWithAccessToBudget.isEmpty()) {
            log.warn("No users with access to this budget.");
            return;
        }

        for (UserEntity user : usersWithAccessToBudget) {
            NotificationEntity notification = new NotificationEntity();
            notification.setActionUser(userMapper.toEntity(actionUser));
            notification.setBudget(budgetMapper.toEntity(budgetDto));
            notification.setType(type);
            notification.setAmount(amount);
            notification.setUser(user);
            notification.setRecipient(user);

            notification = notificationRepository.save(notification);
            String recipient = notification.getRecipient().getEmail();

            try {
                messagingTemplate.convertAndSendToUser(
                        recipient,
                        "/queue/notifications",
                        notification
                );
                log.info("Sent real-time notification to user: {}", recipient);
            } catch (Exception e) {
                log.error("Failed to send real-time notification to user: {}", recipient, e);
            }
        }
    }

    public List<NotificationDto> getNotifications() {
        UserDto userDto = userService.getAuthenticatedUser();
        return notificationMapper.toDtoList(notificationRepository.findNotificationEntitiesByRecipient_UserId(userDto.userId()));
    }

    @Transactional
    public void markNotificationsAsRead(List<Long> notificationIds) {
        notificationRepository.markNotificationsAsRead(notificationIds);
    }
}
