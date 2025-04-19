package com.iaib.tagarakendus.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@Slf4j
@RequiredArgsConstructor
public class NotificationController {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationDto> getNotifications() {
        return notificationService.getNotifications();
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<List<NotificationDto>> markAllAsRead(@RequestBody List<Long> notificationIds) {
        log.info("Marking all the notifications as read: {}", notificationIds);
        return new ResponseEntity<>(notificationService.markNotificationsAsRead(notificationIds), HttpStatus.OK);
    }

}