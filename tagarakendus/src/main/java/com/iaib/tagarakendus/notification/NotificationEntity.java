package com.iaib.tagarakendus.notification;

import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.user.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


@Entity
@Getter
@Setter
@Table(name = "\"notification\"")
public class NotificationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;
    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)
    private UserEntity recipient;
    @ManyToOne
    @JoinColumn(name = "budget_id")
    private BudgetEntity budget;
    @ManyToOne
    @JoinColumn(name = "action_user_id")
    private UserEntity actionUser;
    @Column(name = "message")
    private String message;
    @Column(name = "is_read", nullable = false)
    private boolean read = false;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();


}