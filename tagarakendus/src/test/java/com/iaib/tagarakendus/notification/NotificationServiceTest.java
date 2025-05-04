package com.iaib.tagarakendus.notification;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.category.CategoryDto;
import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserMapper;
import com.iaib.tagarakendus.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private static final String EXPENSE = "expense";

    @Mock
    private UserMapper userMapper;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private UserService userService;

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private BudgetService budgetService;

    @InjectMocks
    private NotificationService notificationService;

    private UserDto authenticatedUser;
    private UserDto userToAddDto;
    private UserEntity author;
    private UserEntity userEntity;
    private BudgetEntity budgetEntity;
    private BudgetDto budgetDto;
    private NotificationEntity savedNotification;
    private List<UserEntity> usersWithAccess;

    @BeforeEach
    void setUp() {
        authenticatedUser = new UserDto(1L, "author@example.com", "author", null);
        userToAddDto = new UserDto(2L, "user@example.com", "User", null);

        userEntity = new UserEntity();
        userEntity.setUserId(2L);
        userEntity.setEmail("user@example.com");
        userEntity.setName("User");

        author = new UserEntity();
        author.setUserId(1L);
        author.setEmail("author@example.com");

        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setCategoryId(1L);
        categoryEntity.setName("Food");
        categoryEntity.setCategoryType(EXPENSE);
        categoryEntity.setAuthor(userEntity);

        CategoryDto categoryDto = new CategoryDto(
                categoryEntity.getCategoryId(),
                categoryEntity.getName(),
                categoryEntity.getCategoryType(),
                null,
                null,
                categoryEntity.getAuthor().getEmail()
        );

        budgetEntity = new BudgetEntity();
        budgetEntity.setBudgetId(1L);
        budgetEntity.setAuthor(author);
        budgetEntity.setEstimate(BigDecimal.TEN);
        budgetEntity.setStartDate(LocalDate.now());
        budgetEntity.setEndDate(LocalDate.now().plusDays(1));
        budgetEntity.setCategory(categoryEntity);

        budgetDto = new BudgetDto(
                budgetEntity.getBudgetId(),
                budgetEntity.getAuthor().getEmail(),
                budgetEntity.getBudgetType(),
                budgetEntity.getEstimate(),
                null,
                null,
                categoryDto,
                "",
                budgetEntity.getStartDate(),
                budgetEntity.getEndDate(),
                false
        );

        savedNotification = new NotificationEntity();
        savedNotification.setRecipient(userEntity);

        usersWithAccess = new ArrayList<>();
        usersWithAccess.add(userEntity);
    }

    private NotificationDto buildNotificationDto(String type, BigDecimal amount, String userEmail) {
        return new NotificationDto(
                null,
                userEntity.getEmail(),
                budgetDto,
                author.getEmail(),
                type,
                amount,
                userEmail,
                false,
                null
        );
    }

    @Test
    void testSendRealTimeNotification_userAdded() {
        NotificationDto notificationDto = buildNotificationDto("userAdded", null, userEntity.getEmail());

        when(userService.getUserByEmail("author@example.com")).thenReturn(authenticatedUser);
        when(userService.getUserByEmail("user@example.com")).thenReturn(userToAddDto);
        when(userMapper.toEntity(authenticatedUser)).thenReturn(author);
        when(userMapper.toEntity(userToAddDto)).thenReturn(userEntity);
        when(budgetService.getUserEntitiesWithAccessToBudgetByBudgetId(1L)).thenReturn(usersWithAccess);
        when(budgetService.getBudgetEntityByBudgetId(1L)).thenReturn(budgetEntity);
        when(notificationRepository.save(any(NotificationEntity.class))).thenReturn(savedNotification);
        when(notificationMapper.toDto(savedNotification)).thenReturn(notificationDto);

        notificationService.sendRealTimeNotification("author@example.com", 1L, "userAdded", null, "user@example.com");

        verify(notificationRepository).save(any(NotificationEntity.class));
        verify(messagingTemplate).convertAndSendToUser("user@example.com", "/queue/notifications", notificationDto);
    }

    @Test
    void testSendRealTimeNotification_userDeleted() {
        NotificationDto notificationDto = buildNotificationDto("userDeleted", null, userEntity.getEmail());

        when(userService.getUserByEmail("author@example.com")).thenReturn(authenticatedUser);
        when(userService.getUserByEmail("user@example.com")).thenReturn(userToAddDto);
        when(userMapper.toEntity(authenticatedUser)).thenReturn(author);
        when(userMapper.toEntity(userToAddDto)).thenReturn(userEntity);
        when(budgetService.getUserEntitiesWithAccessToBudgetByBudgetId(1L)).thenReturn(usersWithAccess);
        when(budgetService.getBudgetEntityByBudgetId(1L)).thenReturn(budgetEntity);
        when(notificationRepository.save(any(NotificationEntity.class))).thenReturn(savedNotification);
        when(notificationMapper.toDto(savedNotification)).thenReturn(notificationDto);

        notificationService.sendRealTimeNotification("author@example.com", 1L, "userDeleted", null, "user@example.com");

        verify(notificationRepository).save(any(NotificationEntity.class));
        verify(messagingTemplate).convertAndSendToUser("user@example.com", "/queue/notifications", notificationDto);
    }

    @Test
    void testSendRealTimeNotification_transactionAdded() {
        BigDecimal amount = new BigDecimal("100.00");
        NotificationDto notificationDto = buildNotificationDto("transactionAdded", amount, null);

        when(userService.getUserByEmail("author@example.com")).thenReturn(authenticatedUser);
        when(userMapper.toEntity(authenticatedUser)).thenReturn(author);
        when(budgetService.getUserEntitiesWithAccessToBudgetByBudgetId(1L)).thenReturn(usersWithAccess);
        when(budgetService.getBudgetEntityByBudgetId(1L)).thenReturn(budgetEntity);
        when(notificationRepository.save(any(NotificationEntity.class))).thenReturn(savedNotification);
        when(notificationMapper.toDto(savedNotification)).thenReturn(notificationDto);

        notificationService.sendRealTimeNotification("author@example.com", 1L, "transactionAdded", amount, null);

        verify(notificationRepository).save(any(NotificationEntity.class));
        verify(messagingTemplate).convertAndSendToUser("user@example.com", "/queue/notifications", notificationDto);
    }

    @Test
    void testSendRealTimeNotification_noUsersWithAccess() {
        NotificationDto notificationDto = buildNotificationDto("userAdded", null, userEntity.getEmail());

        when(userService.getUserByEmail("author@example.com")).thenReturn(authenticatedUser);
        when(userService.getUserByEmail("user@example.com")).thenReturn(userToAddDto);
        when(userMapper.toEntity(authenticatedUser)).thenReturn(author);
        when(userMapper.toEntity(userToAddDto)).thenReturn(userEntity);
        when(budgetService.getUserEntitiesWithAccessToBudgetByBudgetId(1L)).thenReturn(Collections.emptyList());
        when(budgetService.getBudgetEntityByBudgetId(1L)).thenReturn(budgetEntity);
        when(notificationRepository.save(any(NotificationEntity.class))).thenReturn(savedNotification);
        when(notificationMapper.toDto(savedNotification)).thenReturn(notificationDto);

        assertDoesNotThrow(() ->
                notificationService.sendRealTimeNotification("author@example.com", 1L, "userAdded", null, "user@example.com")
        );

        verify(notificationRepository).save(any(NotificationEntity.class));
        verify(messagingTemplate).convertAndSendToUser("user@example.com", "/queue/notifications", notificationDto);
    }

    @Test
    void testSendRealTimeNotification_messagingTemplateThrowsException() {
        NotificationDto notificationDto = buildNotificationDto("userAdded", null, userEntity.getEmail());

        when(userService.getUserByEmail("author@example.com")).thenReturn(authenticatedUser);
        when(userService.getUserByEmail("user@example.com")).thenReturn(userToAddDto);
        when(userMapper.toEntity(authenticatedUser)).thenReturn(author);
        when(userMapper.toEntity(userToAddDto)).thenReturn(userEntity);
        when(budgetService.getUserEntitiesWithAccessToBudgetByBudgetId(1L)).thenReturn(usersWithAccess);
        when(budgetService.getBudgetEntityByBudgetId(1L)).thenReturn(budgetEntity);
        when(notificationRepository.save(any(NotificationEntity.class))).thenReturn(savedNotification);
        when(notificationMapper.toDto(savedNotification)).thenReturn(notificationDto);

        doThrow(new RuntimeException("Messaging error"))
                .when(messagingTemplate).convertAndSendToUser(eq("user@example.com"), eq("/queue/notifications"), any());

        assertDoesNotThrow(() ->
                notificationService.sendRealTimeNotification("author@example.com", 1L, "userAdded", null, "user@example.com")
        );

        verify(notificationRepository).save(any(NotificationEntity.class));
    }

    @Test
    void testGetNotifications_returnsMappedDtos() {
        List<NotificationEntity> notificationEntities = List.of(new NotificationEntity());
        List<NotificationDto> notificationDtos = List.of(buildNotificationDto("userAdded", null, userEntity.getEmail()));

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(notificationRepository.findNotificationEntitiesByRecipient_UserId(eq(authenticatedUser.userId()), any(Sort.class)))
                .thenReturn(notificationEntities);
        when(notificationMapper.toDtoList(notificationEntities)).thenReturn(notificationDtos);

        List<NotificationDto> result = notificationService.getNotifications();

        assertEquals(notificationDtos, result);
        verify(notificationRepository).findNotificationEntitiesByRecipient_UserId(authenticatedUser.userId(), Sort.by(Sort.Order.asc("createdAt")));
        verify(notificationMapper).toDtoList(notificationEntities);
    }

    @Test
    void testMarkNotificationsAsRead_marksAndReturnsDtos() {
        List<Long> notificationIds = List.of(1L, 2L);
        List<NotificationEntity> entities = List.of(new NotificationEntity(), new NotificationEntity());
        List<NotificationDto> dtos = List.of(buildNotificationDto("userAdded", null, userEntity.getEmail()));

        when(notificationRepository.findAllById(notificationIds)).thenReturn(entities);
        when(notificationMapper.toDtoList(entities)).thenReturn(dtos);

        List<NotificationDto> result = notificationService.markNotificationsAsRead(notificationIds);

        assertEquals(dtos, result);
        verify(notificationRepository).markNotificationsAsRead(notificationIds);
        verify(notificationRepository).findAllById(notificationIds);
        verify(notificationMapper).toDtoList(entities);
    }

    @Test
    void testDeleteAllNotificationsForAuthUser_successful() {
        List<NotificationEntity> notifications = List.of(new NotificationEntity());

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(notificationRepository.findNotificationEntitiesByRecipient_UserId(authenticatedUser.userId()))
                .thenReturn(notifications);

        boolean result = notificationService.deleteAllNotificationsForAuthUser();

        assertTrue(result);
        verify(notificationRepository).deleteAll(notifications);
    }

    @Test
    void testDeleteAllNotificationsForAuthUser_noNotifications() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(notificationRepository.findNotificationEntitiesByRecipient_UserId(authenticatedUser.userId()))
                .thenReturn(Collections.emptyList());

        boolean result = notificationService.deleteAllNotificationsForAuthUser();

        assertFalse(result);
        verify(notificationRepository, never()).deleteAll(any());
    }
}
