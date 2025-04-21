package com.iaib.tagarakendus.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@Slf4j
@RequiredArgsConstructor
public class NotificationController {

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

    @DeleteMapping
    public ResponseEntity<Void> deleteNotificationsForUser() {
        if (notificationService.deleteAllNotificationsForAuthUser()) {
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }

}