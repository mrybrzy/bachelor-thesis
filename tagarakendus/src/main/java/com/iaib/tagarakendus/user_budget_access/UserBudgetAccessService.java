package com.iaib.tagarakendus.user_budget_access;


import com.iaib.tagarakendus.budget.*;
import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.notification.NotificationService;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserMapper;
import com.iaib.tagarakendus.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserBudgetAccessService {
    private final BudgetRepository budgetRepository;
    private final UserBudgetAccessRepository userBudgetAccessRepository;
    private final UserBudgetAccessMapper userBudgetAccessMapper;
    private final BudgetService budgetService;
    private final UserService userService;
    private final BudgetRepositoryCustom budgetRepositoryCustom;
    private final UserMapper userMapper;
    private final NotificationService notificationService;


    public UserBudgetAccessDto createUserBudgetAccess(UserBudgetAccessDto userBudgetAccessDto) {
        UserDto authUser = userService.getAuthenticatedUser();

        BudgetEntity budgetToAddUserTo = budgetRepository.findById(userBudgetAccessDto.budgetId())
                .orElseThrow(() -> new ApplicationException("BUDGET_NOT_FOUND"));

        UserDto userToAdd = userService.getUserByEmail(userBudgetAccessDto.userEmail());
        if (userToAdd == null) {
            throw new ApplicationException("NO_USER");
        }

        if (!budgetToAddUserTo.getAuthor().getUserId().equals(authUser.userId())) {
            throw new ApplicationException("USER_BUDGET_NOT_AUTHORIZED");
        }

        if (budgetToAddUserTo.getAuthor().getEmail().equals(userBudgetAccessDto.userEmail())) {
            throw new ApplicationException("USER_IS_AUTHOR");
        }

        if (!budgetService.checkUserCanMakeChanges(authUser, budgetToAddUserTo.getBudgetId())) {
            throw new ApplicationException("NO_ACCESS_TO_MODIFY");
        }

        Optional<UserBudgetAccessEntity> existingAccess = userBudgetAccessRepository
                .findUserBudgetAccessEntityByBudgetIdAndUser_UserId(budgetToAddUserTo.getBudgetId(), userToAdd.userId());

        if (existingAccess.isPresent()) {
            throw new ApplicationException("ALREADY_HAS_ACCESS");
        }

        String role = userBudgetAccessDto.role().toLowerCase();
        if (!List.of("viewer", "editor").contains(role)) {
            throw new ApplicationException("INVALID_ROLE");
        }

        UserBudgetAccessEntity userBudgetAccessEntity = userBudgetAccessMapper.toEntity(userBudgetAccessDto);
        userBudgetAccessEntity.setUser(userMapper.toEntity(userToAdd));
        notificationService.sendRealTimeNotification(authUser.email(), budgetToAddUserTo.getBudgetId(), "userAdded", null, userToAdd.email());
        userBudgetAccessEntity = userBudgetAccessRepository.save(userBudgetAccessEntity);

        return userBudgetAccessMapper.toDto(userBudgetAccessEntity);
    }


    public List<UserBudgetAccessDto> getAccessDtosByBudgetId(Long budgetId) {
        return userBudgetAccessMapper.toDtoList(userBudgetAccessRepository.findAllByBudgetId(budgetId));
    }


    public List<BudgetDto> searchWithAccess(String budgetType, Long categoryId, LocalDate startDate, LocalDate endDate) {
        BudgetService.SearchParams params = budgetService.setSearchParameters(budgetType, startDate, endDate);

        Long userId = params.userId();
        LocalDate start = params.startDate();
        LocalDate end = params.endDate();
        Sort sort = params.sort();

        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntitiesByUser_UserId(userId);

        Set<Long> budgetIds = userBudgetAccessEntities.stream()
                .map(UserBudgetAccessEntity::getBudgetId)
                .collect(Collectors.toSet());

        List<BudgetDto> budgetsWhereUserIsAuthor = budgetService.getBudgetsByAuthorId(userId);

        budgetsWhereUserIsAuthor.stream()
                .map(BudgetDto::budgetId)
                .filter(userBudgetAccessRepository::existsByBudgetId)
                .forEach(budgetIds::add);

        List<BudgetEntity> budgetEntities = budgetRepository.findAllById(budgetIds)
                .stream()
                .filter(budgetEntity -> budgetRepositoryCustom.findByCriteria(
                        budgetEntity.getBudgetId(), null, budgetType, categoryId, start, end, sort
                ).contains(budgetEntity))
                .collect(Collectors.toList());

        return budgetService.calculateBudgetEntity(budgetEntities);
    }


    public Boolean deleteUserBudgetAccess(Long userBudgetAccessId) {
        UserDto user = userService.getAuthenticatedUser();
        Optional<UserBudgetAccessEntity> accessEntity = userBudgetAccessRepository.findById(userBudgetAccessId);
        if (accessEntity.isPresent()) {
            if (budgetService.checkUserCanMakeChanges(user, accessEntity.get().getBudgetId())) {
                userBudgetAccessRepository.deleteById(userBudgetAccessId);
                notificationService.sendRealTimeNotification(user.email(), accessEntity.get().getBudgetId(), "userDeleted", null, accessEntity.get().getUser().getEmail());
                return true;
            }
        }
        return false;
    }
}
