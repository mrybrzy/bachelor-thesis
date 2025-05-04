package com.iaib.tagarakendus.user_budget_access;

import com.iaib.tagarakendus.budget.BudgetDto;
import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.budget.BudgetRepositoryCustom;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.notification.NotificationService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserBudgetAccessServiceTest {

    private static final String EXPENSE = "expense";

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private UserBudgetAccessRepository userBudgetAccessRepository;

    @Mock
    private UserBudgetAccessMapper userBudgetAccessMapper;

    @Mock
    private BudgetService budgetService;

    @Mock
    private UserService userService;

    @Mock
    private BudgetRepositoryCustom budgetRepositoryCustom;

    @Mock
    private UserMapper userMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private UserBudgetAccessService userBudgetAccessService;

    private UserDto authenticatedUser;
    private UserDto userToAddDto;
    private BudgetEntity budgetEntity;
    private UserBudgetAccessDto userBudgetAccessDto;
    private UserBudgetAccessEntity accessEntity;
    private BudgetService.SearchParams searchParams;
    private LocalDate start;
    private LocalDate end;

    @BeforeEach
    void setup() {
        authenticatedUser = new UserDto(1L, "author@example.com", "author", null);
        userToAddDto = new UserDto(2L, "user@example.com", "User", null);
        UserEntity userToAddEntity = new UserEntity();
        userToAddEntity.setEmail("user@example.com");

        budgetEntity = new BudgetEntity();
        budgetEntity.setBudgetId(1L);
        UserEntity author = new UserEntity();
        author.setUserId(1L);
        author.setEmail("author@example.com");
        budgetEntity.setAuthor(author);

        userBudgetAccessDto = new UserBudgetAccessDto(null, 1L, "user@example.com", "viewer");
        accessEntity = new UserBudgetAccessEntity();
        accessEntity.setBudgetId(1L);
        accessEntity.setUser(userToAddEntity);

        start = LocalDate.of(2025, 5, 1);
        end = LocalDate.of(2025, 5, 31);
        searchParams = new BudgetService.SearchParams(1L, start, end.minusDays(1), EXPENSE, Sort.by("startDate"));
    }

    @Test
    void testCreateUserBudgetAccess_success() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));
        when(userService.getUserByEmail("user@example.com")).thenReturn(userToAddDto);
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(true);
        when(userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndUser_UserId(1L, 2L)).thenReturn(Optional.empty());

        UserBudgetAccessEntity mappedEntity = new UserBudgetAccessEntity();
        mappedEntity.setBudgetId(1L);
        when(userBudgetAccessMapper.toEntity(userBudgetAccessDto)).thenReturn(mappedEntity);
        when(userMapper.toEntity(userToAddDto)).thenReturn(new UserEntity());
        when(userBudgetAccessRepository.save(any())).thenReturn(mappedEntity);
        when(userBudgetAccessMapper.toDto(any())).thenReturn(userBudgetAccessDto);

        UserBudgetAccessDto result = userBudgetAccessService.createUserBudgetAccess(userBudgetAccessDto);
        assertEquals(userBudgetAccessDto.budgetId(), result.budgetId());
        verify(notificationService).sendRealTimeNotification(any(), eq(1L), eq("userAdded"), isNull(), eq("user@example.com"));
    }


    @Test
    void testCreateUserBudgetAccess_userNotExist() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));
        when(userService.getUserByEmail("user@example.com")).thenReturn(null);

        ApplicationException ex = assertThrows(ApplicationException.class, () ->
                userBudgetAccessService.createUserBudgetAccess(userBudgetAccessDto));

        assertEquals("NO_USER", ex.getMessage());
    }

    @Test
    void testCreateUserBudgetAccess_canNotMakeChangesNotAuthorized() {
        UserDto notAuthor = new UserDto(99L, "notauthor@example.com", "NA", null);

        when(userService.getAuthenticatedUser()).thenReturn(notAuthor);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));
        when(userService.getUserByEmail("user@example.com")).thenReturn(userToAddDto);

        ApplicationException ex = assertThrows(ApplicationException.class, () ->
                userBudgetAccessService.createUserBudgetAccess(userBudgetAccessDto));

        assertEquals("USER_BUDGET_NOT_AUTHORIZED", ex.getMessage());
    }

    @Test
    void testCreateUserBudgetAccess_addedUserAlreadyHasAccessAuthor() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));
        when(userService.getUserByEmail("author@example.com")).thenReturn(authenticatedUser);

        UserBudgetAccessDto dto = new UserBudgetAccessDto(null, 1L, "author@example.com", "viewer");

        ApplicationException ex = assertThrows(ApplicationException.class, () ->
                userBudgetAccessService.createUserBudgetAccess(dto));

        assertEquals("USER_IS_AUTHOR", ex.getMessage());
    }

    @Test
    void testCreateUserBudgetAccess_canNotMakeChanges() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));
        when(userService.getUserByEmail("user@example.com")).thenReturn(userToAddDto);
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(false);

        ApplicationException ex = assertThrows(ApplicationException.class, () ->
                userBudgetAccessService.createUserBudgetAccess(userBudgetAccessDto));

        assertEquals("NO_ACCESS_TO_MODIFY", ex.getMessage());
    }

    @Test
    void testCreateUserBudgetAccess_userAlreadyHasAccess() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));
        when(userService.getUserByEmail("user@example.com")).thenReturn(userToAddDto);
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(true);
        when(userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndUser_UserId(1L, 2L))
                .thenReturn(Optional.of(new UserBudgetAccessEntity()));

        ApplicationException ex = assertThrows(ApplicationException.class, () ->
                userBudgetAccessService.createUserBudgetAccess(userBudgetAccessDto));

        assertEquals("ALREADY_HAS_ACCESS", ex.getMessage());
    }

    @Test
    void testCreateUserBudgetAccess_budgetDoesNotExist() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetRepository.findById(1L)).thenReturn(Optional.empty());

        ApplicationException ex = assertThrows(ApplicationException.class, () ->
                userBudgetAccessService.createUserBudgetAccess(userBudgetAccessDto));

        assertEquals("BUDGET_NOT_FOUND", ex.getMessage());
    }

    @Test
    void testCreateUserBudgetAccess_roleDoesNotExist() {
        UserBudgetAccessDto invalidRoleDto = new UserBudgetAccessDto(null, 1L, "user@example.com", "admin");

        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(budgetEntity));
        when(userService.getUserByEmail("user@example.com")).thenReturn(userToAddDto);
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(true);
        when(userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndUser_UserId(1L, 2L)).thenReturn(Optional.empty());

        ApplicationException ex = assertThrows(ApplicationException.class, () ->
                userBudgetAccessService.createUserBudgetAccess(invalidRoleDto));

        assertEquals("INVALID_ROLE", ex.getMessage());
    }

    @Test
    void testDeleteUserBudgetAccess_success() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userBudgetAccessRepository.findById(1L)).thenReturn(Optional.of(accessEntity));
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(true);

        Boolean result = userBudgetAccessService.deleteUserBudgetAccess(1L);
        assertTrue(result);
        verify(userBudgetAccessRepository).deleteById(1L);
        verify(notificationService).sendRealTimeNotification("author@example.com", 1L, "userDeleted", null, "user@example.com");
    }

    @Test
    void testDeleteUserBudgetAccess_userCannotModify() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userBudgetAccessRepository.findById(1L)).thenReturn(Optional.of(accessEntity));
        when(budgetService.checkUserCanMakeChanges(authenticatedUser, 1L)).thenReturn(false);

        Boolean result = userBudgetAccessService.deleteUserBudgetAccess(1L);

        assertFalse(result);
        verify(userBudgetAccessRepository, never()).deleteById(anyLong());
        verify(notificationService, never()).sendRealTimeNotification(any(), anyLong(), any(), any(), any());
    }

    @Test
    void testDeleteUserBudgetAccess_entityDoesNotExist() {
        when(userService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(userBudgetAccessRepository.findById(1L)).thenReturn(Optional.empty());

        Boolean result = userBudgetAccessService.deleteUserBudgetAccess(1L);

        assertFalse(result);
        verify(userBudgetAccessRepository, never()).deleteById(anyLong());
        verify(notificationService, never()).sendRealTimeNotification(any(), anyLong(), any(), any(), any());
    }

    @Test
    void testGetAccessDtosByBudgetId_returnsList() {
        List<UserBudgetAccessEntity> entityList = List.of(new UserBudgetAccessEntity());
        List<UserBudgetAccessDto> dtoList = List.of(userBudgetAccessDto);

        when(userBudgetAccessRepository.findAllByBudgetId(1L)).thenReturn(entityList);
        when(userBudgetAccessMapper.toDtoList(entityList)).thenReturn(dtoList);

        List<UserBudgetAccessDto> result = userBudgetAccessService.getAccessDtosByBudgetId(1L);
        assertEquals(1, result.size());
    }

    @Test
    void searchWithAccess_shouldReturnBudgetsViaAccessOnly() {
        when(budgetService.setSearchParameters(EXPENSE, start, end)).thenReturn(searchParams);
        when(userBudgetAccessRepository.findUserBudgetAccessEntitiesByUser_UserId(authenticatedUser.userId())).thenReturn(List.of(accessEntity));
        when(budgetService.getBudgetsByAuthorId(authenticatedUser.userId())).thenReturn(Collections.emptyList());
        when(budgetRepository.findAllById(Collections.singleton(accessEntity.getBudgetId()))).thenReturn(List.of(budgetEntity));
        when(budgetRepositoryCustom.findByCriteria(accessEntity.getBudgetId(), null, EXPENSE, null, start, end.minusDays(1), Sort.by("startDate")))
                .thenReturn(List.of(budgetEntity));

        BudgetDto expectedDto = mock(BudgetDto.class);
        when(budgetService.calculateBudgetEntity(List.of(budgetEntity))).thenReturn(List.of(expectedDto));

        List<BudgetDto> result = userBudgetAccessService.searchWithAccess(EXPENSE, null, start, end);

        assertThat(result).containsExactly(expectedDto);
    }

    @Test
    void searchWithAccess_shouldIncludeAuthoredBudgetsThatAreShared() {
        when(budgetService.setSearchParameters(EXPENSE, start, end)).thenReturn(searchParams);
        when(userBudgetAccessRepository.findUserBudgetAccessEntitiesByUser_UserId(authenticatedUser.userId())).thenReturn(Collections.emptyList());
        BudgetDto authoredDto = new BudgetDto(accessEntity.getBudgetId(), "user@example.com", EXPENSE, BigDecimal.ONE, null, null, null, "", start, end.minusDays(1), false);
        when(budgetService.getBudgetsByAuthorId(authenticatedUser.userId())).thenReturn(List.of(authoredDto));
        when(userBudgetAccessRepository.existsByBudgetId(accessEntity.getBudgetId())).thenReturn(true);
        when(budgetRepository.findAllById(Set.of(accessEntity.getBudgetId()))).thenReturn(List.of(budgetEntity));
        when(budgetRepositoryCustom.findByCriteria(accessEntity.getBudgetId(), null, EXPENSE, null, start, end.minusDays(1), Sort.by("startDate")))
                .thenReturn(List.of(budgetEntity));

        BudgetDto resultDto = mock(BudgetDto.class);
        when(budgetService.calculateBudgetEntity(List.of(budgetEntity))).thenReturn(List.of(resultDto));

        List<BudgetDto> result = userBudgetAccessService.searchWithAccess(EXPENSE, null, start, end);

        assertThat(result).containsExactly(resultDto);
    }

    @Test
    void searchWithAccess_shouldReturnEmptyWhenNoAccessOrAuthorBudgets() {
        when(budgetService.setSearchParameters(EXPENSE, start, end)).thenReturn(searchParams);
        when(userBudgetAccessRepository.findUserBudgetAccessEntitiesByUser_UserId(authenticatedUser.userId())).thenReturn(List.of());
        when(budgetService.getBudgetsByAuthorId(authenticatedUser.userId())).thenReturn(List.of());
        when(budgetRepository.findAllById(any())).thenReturn(List.of());
        when(budgetService.calculateBudgetEntity(List.of())).thenReturn(List.of());

        List<BudgetDto> result = userBudgetAccessService.searchWithAccess(EXPENSE, null, start, end);
        assertThat(result).isEmpty();
    }

    @Test
    void searchWithAccess_shouldFilterOutBudgetsByCriteria() {
        when(budgetService.setSearchParameters(EXPENSE, start, end)).thenReturn(searchParams);
        when(userBudgetAccessRepository.findUserBudgetAccessEntitiesByUser_UserId(authenticatedUser.userId())).thenReturn(List.of(accessEntity));
        when(budgetService.getBudgetsByAuthorId(authenticatedUser.userId())).thenReturn(List.of());
        BudgetEntity entity = mock(BudgetEntity.class);
        when(entity.getBudgetId()).thenReturn(accessEntity.getBudgetId());
        when(budgetRepository.findAllById(Set.of(accessEntity.getBudgetId()))).thenReturn(List.of(entity));
        when(budgetRepositoryCustom.findByCriteria(accessEntity.getBudgetId(), null, EXPENSE, null, start, end.minusDays(1), Sort.by("startDate")))
                .thenReturn(List.of());

        when(budgetService.calculateBudgetEntity(List.of())).thenReturn(List.of());

        List<BudgetDto> result = userBudgetAccessService.searchWithAccess(EXPENSE, null, start, end);
        assertThat(result).isEmpty();
    }
}
