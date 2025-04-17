package com.iaib.tagarakendus.notification;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.user.User;
import com.iaib.tagarakendus.user.UserDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@Slf4j
@RequiredArgsConstructor
public class NotificationController {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    public void sendRealTimeNotification(UserDto actionUser, BudgetDto budgetDto, String message) {
        notificationService.createNotification(actionUser, budgetDto, message);


    }
//        try {
//            messagingTemplate.convertAndSendToUser(
//                    recipient.getUsername(),
//                    "/queue/notifications",
//                    notification
//            );
//            log.info("Sent real-time notification to user: {}", recipient.getUsername());
//        } catch (Exception e) {
//            log.error("Failed to send real-time notification to user: {}", recipient.getUsername(), e);
//        }
//    }

//    public NotificationDto createAndSendNotification(User recipient,
//                                                     User actionUser,
//                                                     Budget budget,
//                                                     String type,
//                                                     String message) {
//        NotificationDto notification = notificationService.createNotification(
//                recipient,
//                actionUser,
//                budget,
//                type,
//                message
//        );
//
//        sendRealTimeNotification(recipient, notification);
//        return notification;
//    }
}