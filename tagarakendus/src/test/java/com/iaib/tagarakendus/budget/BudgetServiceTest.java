package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.category.CategoryDto;
import com.iaib.tagarakendus.category.CategoryEntity;
import com.iaib.tagarakendus.category.CategoryService;
import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.transaction.TransactionDto;
import com.iaib.tagarakendus.transaction.TransactionEntity;
import com.iaib.tagarakendus.transaction.TransactionMapper;
import com.iaib.tagarakendus.transaction.TransactionRepository;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserMapper;
import com.iaib.tagarakendus.user.UserService;
import com.iaib.tagarakendus.user_budget_access.UserBudgetAccessEntity;
import com.iaib.tagarakendus.user_budget_access.UserBudgetAccessRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepositoryCustom budgetRepositoryCustom;

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private BudgetMapper budgetMapper;

    @Mock
    private UserService userService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private UserBudgetAccessRepository userBudgetAccessRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionMapper transactionMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private BudgetService budgetService;

    private UserEntity userEntity;
    private UserDto authenticatedUser;
    private CategoryEntity expenseCategoryEntity;
    private CategoryEntity savingCategoryEntity;
    private CategoryDto expenseCategoryDto;
    private CategoryDto savingCategoryDto;

    @BeforeEach
    void setUp() {
        userEntity = new UserEntity();
        userEntity.setUserId(1L);
        userEntity.setEmail("test@example.com");
        userEntity.setPasswordHash("encodedPasswordHash");
        userEntity.setName("John");

        authenticatedUser = new UserDto(1L, "test@example.com", "John", null);

        expenseCategoryEntity = new CategoryEntity();
        expenseCategoryEntity.setCategoryId(1L);
        expenseCategoryEntity.setName("Food");
        expenseCategoryEntity.setCategoryType("expense");
        expenseCategoryEntity.setAuthor(userEntity);

        savingCategoryEntity = new CategoryEntity();
        savingCategoryEntity.setCategoryId(2L);
        savingCategoryEntity.setName("Food");
        savingCategoryEntity.setCategoryType("saving");
        savingCategoryEntity.setAuthor(userEntity);


        expenseCategoryDto = new CategoryDto(1L, "Food", "expense", null, null, "test@example.com");
        savingCategoryDto = new CategoryDto(2L, "Food", "saving", null, null, "test@example.com");

    }

    @Test
    void createBudget_shouldReturnBudgetDto_whenValidBudget() {
        BudgetDto expenseBudgetDto = new BudgetDto(
                1L,
                authenticatedUser.email(),
                "expense",
                BigDecimal.valueOf(10),
                null, null,
                expenseCategoryDto, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 1).plusDays(30),
                false
        );
        BudgetDto savingBudgetDto = new BudgetDto(
                2L,
                authenticatedUser.email(),
                "saving",
                BigDecimal.valueOf(10),
                null, null,
                savingCategoryDto, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 1).plusDays(30),
                false
        );
        List<BudgetDto> budgets = List.of(expenseBudgetDto, savingBudgetDto);
        BudgetEntity budgetEntity = new BudgetEntity();
        when(userService.getUserByEmail(authenticatedUser.email())).thenReturn(authenticatedUser);

        for (BudgetDto budgetDto : budgets) {
            when(categoryService.checkIfCategoryExists(budgetDto.category().categoryId())).thenReturn(true);
            when(budgetMapper.toEntity(budgetDto)).thenReturn(budgetEntity);
            when(budgetRepository.save(budgetEntity)).thenReturn(budgetEntity);
            when(budgetMapper.toDto(budgetEntity)).thenReturn(budgetDto);

            BudgetDto result = budgetService.createBudget(budgetDto);

            assertThat(result).isNotNull();
            assertThat(result.budgetId()).isEqualTo(budgetDto.budgetId());
            assertThat(result.authorEmail()).isEqualTo(budgetDto.authorEmail());
            assertThat(result.budgetType()).isEqualTo(budgetDto.budgetType());
            assertThat(result.estimate()).isEqualTo(budgetDto.estimate());
            assertThat(result.total()).isEqualTo(budgetDto.total());
            assertThat(result.variance()).isEqualTo(budgetDto.variance());
            assertThat(result.category()).isNotNull();
            assertThat(result.category().categoryId()).isEqualTo(budgetDto.category().categoryId());
            assertThat(result.category().name()).isEqualTo(budgetDto.category().name());
            assertThat(result.description()).isEqualTo(budgetDto.description());
            assertThat(result.startDate()).isEqualTo(budgetDto.startDate());
            assertThat(result.endDate()).isEqualTo(budgetDto.endDate());
            assertThat(result.shared()).isEqualTo(budgetDto.shared());
        }
    }


    @Test
    void createBudget_shouldThrowException_whenCategoryDoesNotExist() {
        BudgetDto budgetDto = new BudgetDto(
                1L,
                authenticatedUser.email(),
                "expense",
                BigDecimal.valueOf(10),
                null, null,
                expenseCategoryDto, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 1).plusDays(30),
                false
        );

        when(userService.getUserByEmail(authenticatedUser.email())).thenReturn(authenticatedUser);
        when(categoryService.checkIfCategoryExists(1L)).thenReturn(false);

        assertThatThrownBy(() -> budgetService.createBudget(budgetDto))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("CATEGORY_NOT_EXIST");
    }

    @Test
    void createBudget_shouldThrowException_whenCategoryIsNull() {
        BudgetDto budgetDto = new BudgetDto(
                1L,
                authenticatedUser.email(),
                "expense",
                BigDecimal.TEN,
                null, null,
                null, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 30),
                false
        );

        assertThatThrownBy(() -> budgetService.createBudget(budgetDto))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("CATEGORY_REQUIRED");
    }

    @Test
    void createBudget_shouldThrowException_whenUserDoesNotExist() {
        BudgetDto budgetDto = new BudgetDto(
                1L,
                "nonexistent@example.com",
                "expense",
                BigDecimal.TEN,
                null, null,
                expenseCategoryDto, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 30),
                false
        );

        when(userService.getUserByEmail("nonexistent@example.com")).thenReturn(null);

        assertThatThrownBy(() -> budgetService.createBudget(budgetDto))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("USER_DOES_NOT_EXIST");
    }

    @Test
    void createBudget_shouldThrowException_whenStartDateAfterEndDate() {
        BudgetDto budgetDto = new BudgetDto(
                1L,
                authenticatedUser.email(),
                "expense",
                BigDecimal.TEN,
                null, null,
                expenseCategoryDto, "",
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 5, 1),
                false
        );

        when(userService.getUserByEmail(authenticatedUser.email())).thenReturn(authenticatedUser);
        when(categoryService.checkIfCategoryExists(expenseCategoryDto.categoryId())).thenReturn(true);

        assertThatThrownBy(() -> budgetService.createBudget(budgetDto))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("START_DATE_AFTER_END_DATE");
    }

    @Test
    void createBudget_shouldThrowException_whenEstimateIsNegative() {
        BudgetDto budgetDto = new BudgetDto(
                1L,
                authenticatedUser.email(),
                "expense",
                BigDecimal.valueOf(-5),
                null, null,
                expenseCategoryDto, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 30),
                false
        );

        when(userService.getUserByEmail(authenticatedUser.email())).thenReturn(authenticatedUser);
        when(categoryService.checkIfCategoryExists(expenseCategoryDto.categoryId())).thenReturn(true);

        assertThatThrownBy(() -> budgetService.createBudget(budgetDto))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("ESTIMATE_CAN_NOT_BE_ZERO");
    }

    @Test
    void createBudget_shouldThrowException_whenEstimateTooHigh() {
        BudgetDto budgetDto = new BudgetDto(
                1L,
                authenticatedUser.email(),
                "expense",
                new BigDecimal("100000000"),
                null, null,
                expenseCategoryDto, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 30),
                false
        );

        when(userService.getUserByEmail(authenticatedUser.email())).thenReturn(authenticatedUser);
        when(categoryService.checkIfCategoryExists(expenseCategoryDto.categoryId())).thenReturn(true);

        assertThatThrownBy(() -> budgetService.createBudget(budgetDto))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("ESTIMATE_CAN_NOT_BE_GREATER_THAN_ESTIMATE");
    }


    @Test
    void checkUserCanMakeChanges_shouldReturnTrue_whenUserIsAuthor() {
        BudgetEntity budgetEntity = new BudgetEntity();
        budgetEntity.setAuthor(userEntity);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));

        boolean result = budgetService.checkUserCanMakeChanges(authenticatedUser, 1L);

        assertThat(result).isTrue();
    }

    @Test
    void checkUserCanMakeChanges_shouldReturnFalse_whenUserIsNotAuthorAndNoAccess() {
        UserEntity notAuthor = new UserEntity();
        notAuthor.setEmail("notAuthor@example.com");
        notAuthor.setUserId(2L);

        UserDto notAuthorDto = new UserDto(2L, "notAuthor@example.com", "notAuthor", null);

        BudgetEntity budgetEntity = new BudgetEntity();
        budgetEntity.setAuthor(userEntity);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));
        when(userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndUser_UserId(1L, notAuthor.getUserId()))
                .thenReturn(Optional.empty());

        boolean result = budgetService.checkUserCanMakeChanges(notAuthorDto, 1L);
        System.out.println(result);

        assertFalse(result);
    }

    @Test
    void getBudgetDtoById_shouldReturnBudgetDto_whenFound() {
        BudgetDto expenseBudgetDto = new BudgetDto(
                1L,
                authenticatedUser.email(),
                "expense",
                BigDecimal.valueOf(10),
                null, null,
                expenseCategoryDto, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 1).plusDays(30),
                false
        );
        BudgetEntity budgetEntity = new BudgetEntity();
        budgetEntity.setBudgetId(1L);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));
        when(budgetMapper.toDto(budgetEntity)).thenReturn(expenseBudgetDto);


        BudgetDto result = budgetService.getBudgetDtoById(1L);


        assertNotNull(result);
    }

    @Test
    void getBudgetDtoById_shouldReturnNull_whenNotFound() {
        when(budgetRepository.findById(1L)).thenReturn(Optional.empty());

        BudgetDto result = budgetService.getBudgetDtoById(1L);

        assertNull(result);
    }

    @Test
    void calculateBudgetEntity_shouldCalculateTotalAndVariance() {
        BudgetDto expenseBudgetDto = new BudgetDto(
                1L,
                authenticatedUser.email(),
                "expense",
                BigDecimal.valueOf(10),
                null, null,
                expenseCategoryDto, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 1).plusDays(30),
                false
        );

        BudgetEntity budgetEntity = new BudgetEntity();
        budgetEntity.setBudgetId(1L);
        budgetEntity.setEstimate(BigDecimal.valueOf(100));

        List<TransactionDto> transactions = List.of(
                new TransactionDto(1L, authenticatedUser.email(), 1L, BigDecimal.valueOf(30), "", null),
                new TransactionDto(2L, authenticatedUser.email(), 1L, BigDecimal.valueOf(20), "", null)
        );

        List<TransactionEntity> transactionEntities = List.of(
                new TransactionEntity(1L, null, null, BigDecimal.valueOf(30), "", null),
                new TransactionEntity(2L, null, null, BigDecimal.valueOf(20), "", null)
        );

        when(transactionRepository.findByBudgetId(1L)).thenReturn(transactionEntities);
        when(transactionMapper.toDtoList(transactionEntities)).thenReturn(transactions);
        when(userBudgetAccessRepository.existsByBudgetId(1L)).thenReturn(false);
        when(budgetMapper.toDtoList(any())).thenReturn(List.of(expenseBudgetDto));

        List<BudgetDto> result = budgetService.calculateBudgetEntity(List.of(budgetEntity));

        assertThat(result).isNotNull();
        assertThat(budgetEntity.getTotal()).isEqualTo(BigDecimal.valueOf(50));
        assertThat(budgetEntity.getVariance()).isEqualTo(BigDecimal.valueOf(50));
        assertFalse(budgetEntity.getShared());
    }


    @Test
    void getTransactionBudgetTotalAmount_shouldReturnSumOfTransactions() {
        List<TransactionDto> transactions = List.of(
                new TransactionDto(1L, authenticatedUser.email(), 1L, BigDecimal.valueOf(30), "", null),
                new TransactionDto(2L, authenticatedUser.email(), 1L, BigDecimal.valueOf(20), "", null)
        );
        when(transactionRepository.findByBudgetId(1L)).thenReturn(List.of());
        when(transactionMapper.toDtoList(any())).thenReturn(transactions);

        BigDecimal result = budgetService.getTransactionBudgetTotalAmount(1L);

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(50));
    }

    @Test
    void getBudgetEntityByBudgetId_shouldReturnEntity() {
        BudgetEntity budgetEntity = new BudgetEntity();
        budgetEntity.setBudgetId(1L);

        when(budgetRepository.getBudgetEntityByBudgetId(1L)).thenReturn(budgetEntity);

        BudgetEntity result = budgetService.getBudgetEntityByBudgetId(1L);

        assertThat(result).isNotNull();
        assertThat(result.getBudgetId()).isEqualTo(1L);
    }

    @Test
    void getBudgetsByAuthorId_shouldReturnListOfBudgets() {
        BudgetDto expenseBudgetDto = new BudgetDto(
                1L,
                authenticatedUser.email(),
                "expense",
                BigDecimal.valueOf(10),
                null, null,
                expenseCategoryDto, "",
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 1).plusDays(30),
                false
        );
        List<BudgetEntity> entities = List.of(new BudgetEntity());
        List<BudgetDto> dtos = List.of(expenseBudgetDto);

        when(budgetRepository.getBudgetEntitiesByAuthor_UserId(1L)).thenReturn(entities);
        when(budgetMapper.toDtoList(entities)).thenReturn(dtos);

        List<BudgetDto> result = budgetService.getBudgetsByAuthorId(1L);

        assertThat(result).isNotNull();
        assertThat(result.size()).isEqualTo(1);
    }

    @Test
    void search_shouldReturnFilteredBudgets() {
        LocalDate inputStartDate = LocalDate.of(2025, 5, 1);
        LocalDate inputEndDate = LocalDate.of(2025, 5, 30);
        LocalDate adjustedEndDate = inputEndDate.minusDays(1);

        Long budgetId = 1L;

        BudgetDto budgetDto = new BudgetDto(
                budgetId, "user@example.com", "expense", BigDecimal.TEN, null, null, null, "",
                inputStartDate, adjustedEndDate, false
        );

        BudgetEntity budgetEntity = new BudgetEntity();
        budgetEntity.setBudgetId(budgetId);
        budgetEntity.setEstimate(BigDecimal.TEN);

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetMapper.toDtoList(List.of(budgetEntity))).thenReturn(List.of(budgetDto));
        when(budgetRepository.getBudgetEntitiesByAuthor_UserId(1L)).thenReturn(List.of(budgetEntity));
        when(userBudgetAccessRepository.existsByBudgetId(budgetId)).thenReturn(false);
        when(budgetRepository.findAllById(Set.of(budgetId))).thenReturn(List.of(budgetEntity));

        when(budgetRepositoryCustom.findByCriteria(
                eq(budgetId), eq(1L), eq("expense"), isNull(),
                eq(inputStartDate), eq(adjustedEndDate), eq(Sort.by("startDate"))
        )).thenReturn(List.of(budgetEntity));

        List<BudgetDto> result = budgetService.search("expense", null, inputStartDate, inputEndDate);

        assertThat(result).hasSize(1);

        verify(budgetRepositoryCustom).findByCriteria(
                eq(budgetId), eq(1L), eq("expense"), isNull(),
                eq(inputStartDate), eq(adjustedEndDate), eq(Sort.by("startDate"))
        );
    }

    @Test
    void search_shouldThrowExceptionWhenUserIsNull() {
        when(userService.getAuthenticatedUser()).thenReturn(null);

        assertThatThrownBy(() -> budgetService.setSearchParameters("expense", LocalDate.now(), LocalDate.now()))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("USER_DOES_NOT_EXIST");
    }


    @Test
    void search_shouldThrowException_whenStartDateIsNull() {
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                budgetService.search("expense", null, null, LocalDate.now())
        );
        assertEquals("START_DATE_CAN_NOT_BE_NULL", exception.getMessage());
    }

    @Test
    void search_shouldThrowException_whenEndDateIsNull() {
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                budgetService.search("expense", null, LocalDate.now(), null)
        );
        assertEquals("END_DATE_CAN_NOT_BE_NULL", exception.getMessage());
    }

    @Test
    void search_shouldThrowException_whenStartDateAfterEndDate() {
        LocalDate start = LocalDate.of(2025, 6, 1);
        LocalDate end = LocalDate.of(2025, 5, 1);
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                budgetService.search("expense", null, start, end)
        );
        assertEquals("START_DATE_AFTER_END_DATE", exception.getMessage());
    }

    @Test
    void search_shouldSetDefaultStartDateWhenNull() {
        LocalDate now = LocalDate.of(2025, 5, 2);
        try (MockedStatic<LocalDate> localDateMock = Mockito.mockStatic(LocalDate.class, CALLS_REAL_METHODS)) {
            localDateMock.when(LocalDate::now).thenReturn(now);

            UserDto user = mock(UserDto.class);
            when(user.userId()).thenReturn(123L);
            when(userService.getAuthenticatedUser()).thenReturn(user);

            LocalDate endDate = LocalDate.of(2025, 6, 1);
            BudgetService.SearchParams params = budgetService.setSearchParameters("income", null, endDate);

            assertThat(params.userId()).isEqualTo(123L);
            assertThat(params.startDate()).isEqualTo(LocalDate.of(2025, 1, 1));
            assertThat(params.endDate()).isEqualTo(LocalDate.of(2025, 5, 31));
            assertThat(params.budgetType()).isEqualTo("income");
            assertThat(params.sort().getOrderFor("startDate").getDirection()).isEqualTo(Sort.Direction.ASC);
        }
    }

    @Test
    void search_shouldSetDefaultEndDateWhenNull() {
        LocalDate now = LocalDate.of(2025, 5, 2);
        try (MockedStatic<LocalDate> localDateMock = Mockito.mockStatic(LocalDate.class, CALLS_REAL_METHODS)) {
            localDateMock.when(LocalDate::now).thenReturn(now);

            UserDto user = mock(UserDto.class);
            when(user.userId()).thenReturn(456L);
            when(userService.getAuthenticatedUser()).thenReturn(user);

            LocalDate startDate = LocalDate.of(2025, 3, 15);
            BudgetService.SearchParams params = budgetService.setSearchParameters("expense", startDate, null);

            assertThat(params.userId()).isEqualTo(456L);
            assertThat(params.startDate()).isEqualTo(startDate);
            assertThat(params.endDate()).isEqualTo(LocalDate.of(2025, 5, 31));
        }
    }

    @Test
    void search_shouldAdjustEndDateWhenNotNull() {
        UserDto user = mock(UserDto.class);
        when(user.userId()).thenReturn(789L);
        when(userService.getAuthenticatedUser()).thenReturn(user);

        LocalDate start = LocalDate.of(2025, 4, 1);
        LocalDate end = LocalDate.of(2025, 4, 15);

        BudgetService.SearchParams params = budgetService.setSearchParameters("expense", start, end);

        assertThat(params.startDate()).isEqualTo(start);
        assertThat(params.endDate()).isEqualTo(end.minusDays(1));
    }

    @Test
    void shouldReturnAllUsersWithAccessIncludingAuthor() {
        Long budgetId = 1L;

        UserEntity editorUser = new UserEntity();
        editorUser.setEmail("editor@example.com");

        UserBudgetAccessEntity accessEntity = new UserBudgetAccessEntity();
        accessEntity.setUser(editorUser);

        UserEntity authorUser = new UserEntity();
        authorUser.setEmail("author@example.com");

        BudgetEntity budgetEntity = new BudgetEntity();
        budgetEntity.setAuthor(authorUser);

        when(userBudgetAccessRepository.findAllByBudgetId(budgetId)).thenReturn(List.of(accessEntity));
        when(budgetService.getBudgetEntityByBudgetId(budgetId)).thenReturn(budgetEntity);

        List<UserEntity> result = budgetService.getUserEntitiesWithAccessToBudgetByBudgetId(budgetId);

        assertThat(result).containsExactlyInAnyOrder(editorUser, authorUser);
    }

    @Test
    void shouldReturnEmailsOfUsersWithEditorRole() {
        Long budgetId = 2L;

        UserEntity editor1 = new UserEntity();
        editor1.setEmail("editor1@example.com");

        UserEntity editor2 = new UserEntity();
        editor2.setEmail("editor2@example.com");

        UserEntity nullEmailUser = new UserEntity();

        UserBudgetAccessEntity access1 = new UserBudgetAccessEntity();
        access1.setUser(editor1);

        UserBudgetAccessEntity access2 = new UserBudgetAccessEntity();
        access2.setUser(editor2);

        UserBudgetAccessEntity access3 = new UserBudgetAccessEntity();
        access3.setUser(nullEmailUser);

        when(userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndRole(budgetId, "editor"))
                .thenReturn(List.of(access1, access2, access3));

        Set<String> result = budgetService.getUserEmailsWithAccessRoleEditorByBudgetId(budgetId);

        assertThat(result).containsExactlyInAnyOrder("editor1@example.com", "editor2@example.com");
    }

}
