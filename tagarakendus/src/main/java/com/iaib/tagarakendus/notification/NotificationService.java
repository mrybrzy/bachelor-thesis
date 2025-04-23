package com.iaib.tagarakendus.notification;

import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserMapper;
import com.iaib.tagarakendus.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserMapper userMapper;
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserService userService;
    private final NotificationMapper notificationMapper;
    private final BudgetService budgetService;

    public void sendRealTimeNotification(String actionUserEmail, Long budgetId, String type, BigDecimal amount, String userEmail) {
        List<UserEntity> usersWithAccessToBudget = budgetService.getUserEntitiesWithAccessToBudgetByBudgetId(budgetId);
        UserEntity actionUserEntity = userMapper.toEntity(userService.getUserByEmail(actionUserEmail));
        usersWithAccessToBudget.removeIf(user -> user.getEmail().equals(actionUserEmail));
        BudgetEntity budgetEntity = budgetService.getBudgetEntityByBudgetId(budgetId);
        UserEntity userEntity = userMapper.toEntity(userService.getUserByEmail(userEmail));


        if (userEmail != null) {
            String typeToSend;
            if (type.equals("userAdded")) {
                typeToSend = "added";
            } else {
                typeToSend = "deleted";
            }

            NotificationEntity notification = new NotificationEntity();
            notification.setActionUser(actionUserEntity);
            notification.setBudget(budgetEntity);
            notification.setType(typeToSend);
            notification.setAmount(amount);
            notification.setUser(userEntity);
            notification.setRecipient(userEntity);

            notification = notificationRepository.save(notification);
            NotificationDto notificationDto = notificationMapper.toDto(notification);

            try {
                messagingTemplate.convertAndSendToUser(
                        userEntity.getEmail(),
                        "/queue/notifications",
                        notificationDto
                );
                log.info("Sent real-time notification to added user: {}", userEntity.getEmail());
            } catch (Exception e) {
                log.error("Failed to send notification to newly added user: {}", userEntity.getEmail(), e);
            }
            if (usersWithAccessToBudget.isEmpty()) {
                log.warn("No users with access to this budget.");
                return;
            }
            usersWithAccessToBudget.remove(userEntity);
        }
        for (UserEntity recipient : usersWithAccessToBudget) {

            NotificationEntity notification = new NotificationEntity();
            notification.setActionUser(actionUserEntity);
            notification.setBudget(budgetEntity);
            notification.setType(type);
            notification.setAmount(amount);
            notification.setUser(userEntity);
            notification.setRecipient(recipient);

            notification = notificationRepository.save(notification);
            NotificationDto notificationDto = notificationMapper.toDto(notification);

            try {
                messagingTemplate.convertAndSendToUser(
                        recipient.getEmail(),
                        "/queue/notifications",
                        notificationDto
                );
                log.info("Sent real-time notification to user: {}", recipient.getEmail());
            } catch (Exception e) {
                log.error("Failed to send notification to user: {}", recipient.getEmail(), e);
            }
        }
    }


    public List<NotificationDto> getNotifications() {
        UserDto userDto = userService.getAuthenticatedUser();
        Sort sort = Sort.by(Sort.Order.asc("createdAt"));

        return notificationMapper.toDtoList(notificationRepository.findNotificationEntitiesByRecipient_UserId(userDto.userId(), sort));
    }

    @Transactional
    public List<NotificationDto> markNotificationsAsRead(List<Long> notificationIds) {
        notificationRepository.markNotificationsAsRead(notificationIds);
        return notificationMapper.toDtoList(notificationRepository.findAllById(notificationIds));
    }

    public boolean deleteAllNotificationsForAuthUser() {
        UserDto userDto = userService.getAuthenticatedUser();
        List<NotificationEntity> notifications = notificationRepository.findNotificationEntitiesByRecipient_UserId(userDto.userId());
        if (notifications.isEmpty()) {
            return false;
        }
        notificationRepository.deleteAll(notifications);
        return true;
    }

}
