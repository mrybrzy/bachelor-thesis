package com.iaib.tagarakendus.transaction;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.category.CategoryDto;
import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.notification.NotificationService;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserMapper;
import com.iaib.tagarakendus.user.UserRepository;
import com.iaib.tagarakendus.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    private static final String EXPENSE = "expense";

    @InjectMocks
    private TransactionService transactionService;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionMapper transactionMapper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private BudgetService budgetService;

    @Mock
    private UserService userService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private NotificationService notificationService;

    private UserEntity userEntity;
    private UserDto authenticatedUser;
    private BudgetEntity expenseBudgetEntity;
    private BudgetDto expenseBudgetDto;
    private TransactionEntity expenseTransactionEntity;

    @BeforeEach
    void setup() {
        userEntity = new UserEntity();
        userEntity.setUserId(1L);
        userEntity.setEmail("user@example.com");
        userEntity.setPasswordHash("encodedPasswordHash");
        userEntity.setName("John");

        authenticatedUser = new UserDto(null, "user@example.com", "John", null);

        CategoryEntity expenseCategoryEntity = new CategoryEntity();
        expenseCategoryEntity.setCategoryId(1L);
        expenseCategoryEntity.setName("Food");
        expenseCategoryEntity.setCategoryType(EXPENSE);
        expenseCategoryEntity.setAuthor(userEntity);

        CategoryDto expenseCategoryDto = new CategoryDto(
                1L, "Food", EXPENSE, null, null, "user@example.com"
        );

        expenseBudgetEntity = new BudgetEntity();
        expenseBudgetEntity.setBudgetId(1L);
        expenseBudgetEntity.setAuthor(userEntity);
        expenseBudgetEntity.setBudgetType(EXPENSE);
        expenseBudgetEntity.setEstimate(BigDecimal.TEN);
        expenseBudgetEntity.setStartDate(LocalDate.now());
        expenseBudgetEntity.setEndDate(LocalDate.now().plusDays(1));
        expenseBudgetEntity.setCategory(expenseCategoryEntity);

        expenseBudgetDto = new BudgetDto(
                1L, EXPENSE, "user@example.com", BigDecimal.TEN, null, null,
                expenseCategoryDto, null, expenseBudgetEntity.getStartDate(),
                expenseBudgetEntity.getEndDate(), null
        );

        expenseTransactionEntity = new TransactionEntity();
        expenseTransactionEntity.setTransactionId(1L);
        expenseTransactionEntity.setUser(userEntity);
        expenseTransactionEntity.setBudgetId(1L);
        expenseTransactionEntity.setAmount(BigDecimal.valueOf(100));
        expenseTransactionEntity.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void createTransaction_success() {
        TransactionDto dto = new TransactionDto(1L, "user@example.com", 1L, BigDecimal.valueOf(100), "Test transaction", LocalDateTime.now());

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userRepository.findUserEntityByEmail("user@example.com")).thenReturn(Optional.of(userEntity));
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(expenseBudgetEntity));
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(true);
        when(budgetService.calculateBudgetEntity(List.of(expenseBudgetEntity))).thenReturn(List.of(expenseBudgetDto));
        when(transactionMapper.toEntity(dto)).thenReturn(expenseTransactionEntity);
        when(userService.getUserByEmail("user@example.com")).thenReturn(authenticatedUser);
        when(userMapper.toEntity(authenticatedUser)).thenReturn(userEntity);
        when(transactionRepository.save(any())).thenReturn(expenseTransactionEntity);
        when(transactionMapper.toDto(any())).thenReturn(dto);

        TransactionDto result = transactionService.createTransaction(dto);

        assertEquals(dto, result);
        verify(notificationService).sendRealTimeNotification(any(), eq(1L), eq("transactionAdded"), any(), isNull());
    }

    @Test
    void createTransaction_userNotFound_throwsException() {
        TransactionDto dto = new TransactionDto(1L, "user@example.com", 1L, BigDecimal.valueOf(100), "Test", LocalDateTime.now());

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userRepository.findUserEntityByEmail("user@example.com")).thenReturn(Optional.empty());

        ApplicationException ex = assertThrows(ApplicationException.class, () -> transactionService.createTransaction(dto));
        assertEquals("NO_USER", ex.getMessage());
    }

    @Test
    void createTransaction_budgetNotFound_throwsException() {
        TransactionDto dto = new TransactionDto(1L, "user@example.com", 1L, BigDecimal.valueOf(100), "Test", LocalDateTime.now());

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userRepository.findUserEntityByEmail("user@example.com")).thenReturn(Optional.of(userEntity));
        when(budgetRepository.findById(1L)).thenReturn(Optional.empty());

        ApplicationException ex = assertThrows(ApplicationException.class, () -> transactionService.createTransaction(dto));
        assertEquals("NO_BUDGET", ex.getMessage());
    }

    @Test
    void createTransaction_noPermission_throwsException() {
        TransactionDto dto = new TransactionDto(1L, "user@example.com", 1L, BigDecimal.valueOf(100), "Test", LocalDateTime.now());

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userRepository.findUserEntityByEmail("user@example.com")).thenReturn(Optional.of(userEntity));
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(expenseBudgetEntity));
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(false);

        ApplicationException ex = assertThrows(ApplicationException.class, () -> transactionService.createTransaction(dto));
        assertEquals("NO_PERMISSION", ex.getMessage());
    }

    @Test
    void createTransaction_invalidBudgetType_throwsException() {
        BudgetEntity invalidBudget = new BudgetEntity();
        invalidBudget.setBudgetId(1L);
        invalidBudget.setBudgetType("income");// not supported

        TransactionDto dto = new TransactionDto(1L, "user@example.com", 1L, BigDecimal.valueOf(100), "Test", LocalDateTime.now());

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userRepository.findUserEntityByEmail("user@example.com")).thenReturn(Optional.of(userEntity));
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(invalidBudget));
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(true);

        ApplicationException ex = assertThrows(ApplicationException.class, () -> transactionService.createTransaction(dto));
        assertEquals("INVALID_BUDGET_TYPE", ex.getMessage());
    }

    @Test
    void createTransaction_invalidAmountZero_throwsException() {
        TransactionDto dto = new TransactionDto(1L, "user@example.com", 1L, BigDecimal.ZERO, "Test", LocalDateTime.now());

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userRepository.findUserEntityByEmail("user@example.com")).thenReturn(Optional.of(userEntity));
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(expenseBudgetEntity));
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(true);

        ApplicationException ex = assertThrows(ApplicationException.class, () -> transactionService.createTransaction(dto));
        assertEquals("INVALID_AMOUNT", ex.getMessage());
    }

    @Test
    void createTransaction_amountExceedsLimit_throwsException() {
        TransactionDto dto = new TransactionDto(1L, "user@example.com", 1L, new BigDecimal("100000000"), "Test", LocalDateTime.now());

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userRepository.findUserEntityByEmail("user@example.com")).thenReturn(Optional.of(userEntity));
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(expenseBudgetEntity));
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(true);

        ApplicationException ex = assertThrows(ApplicationException.class, () -> transactionService.createTransaction(dto));
        assertEquals("ESTIMATE_CAN_NOT_BE_GREATER_THAN_ESTIMATE", ex.getMessage());
    }

    @Test
    void deleteTransactionById_success() {
        TransactionEntity entity = new TransactionEntity();
        entity.setBudgetId(1L);

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(true);

        boolean result = transactionService.deleteTransactionById(1L);
        assertTrue(result);
        verify(transactionRepository).deleteById(1L);
    }

    @Test
    void deleteTransactionById_noTransaction_throwsException() {
        when(transactionRepository.findById(1L)).thenReturn(Optional.empty());

        ApplicationException ex = assertThrows(ApplicationException.class, () -> transactionService.deleteTransactionById(1L));
        assertEquals("NO_TRANSACTION", ex.getMessage());
    }

    @Test
    void deleteTransactionById_noPermission_throwsException() {
        TransactionEntity entity = new TransactionEntity();
        entity.setBudgetId(1L);

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(false);

        ApplicationException ex = assertThrows(ApplicationException.class, () -> transactionService.deleteTransactionById(1L));
        assertEquals("NO_PERMISSION", ex.getMessage());
    }

    @Test
    void getTransactionsByBudgetId_returnsList() {
        TransactionEntity entity = new TransactionEntity();
        TransactionDto dto = new TransactionDto(1L, "user@example.com", 1L, BigDecimal.valueOf(100), "Test transaction", LocalDateTime.now());

        when(budgetRepository.findById(1L)).thenReturn(Optional.of(expenseBudgetEntity));
        when(transactionRepository.findByBudgetId(1L)).thenReturn(List.of(entity));
        when(transactionMapper.toDtoList(List.of(entity))).thenReturn(List.of(dto));

        List<TransactionDto> result = transactionService.getTransactionsByBudgetId(1L);

        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
    }

    @Test
    void getTransactionsByBudgetId_noBudget_throwsException() {
        when(budgetRepository.findById(1L)).thenReturn(Optional.empty());

        ApplicationException ex = assertThrows(ApplicationException.class, () -> transactionService.getTransactionsByBudgetId(1L));
        assertEquals("NO_BUDGET", ex.getMessage());
    }

    @Test
    void getTransactionsByBudgetIdSortedByCreatedAt_returnsSortedList() {
        Long budgetId = 1L;
        TransactionEntity entity = new TransactionEntity();
        TransactionDto dto = new TransactionDto(1L, "user@example.com", budgetId, BigDecimal.valueOf(100), "Test", LocalDateTime.now());

        when(transactionRepository.findTransactionEntitiesByBudgetId(budgetId, Sort.by(Sort.Order.asc("createdAt"))))
                .thenReturn(List.of(entity));
        when(transactionMapper.toDtoList(List.of(entity))).thenReturn(List.of(dto));

        List<TransactionDto> result = transactionService.getTransactionsByBudgetIdSortedByCreatedAt(budgetId);

        assertEquals(1, result.size());
        assertEquals(dto, result.get(0));
    }
}