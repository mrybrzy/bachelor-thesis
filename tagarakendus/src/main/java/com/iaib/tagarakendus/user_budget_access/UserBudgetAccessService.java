package com.iaib.tagarakendus.user_budget_access;


import com.iaib.tagarakendus.budget.*;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserMapper;
import com.iaib.tagarakendus.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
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


    public UserBudgetAccessDto createUserBudgetAccess(UserBudgetAccessDto userBudgetAccessDto) {
        UserDto authUser = userService.getAuthenticatedUser();

        BudgetEntity budgetToAddUserTo = budgetRepository.findById(userBudgetAccessDto.budgetId())
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));

        UserDto userToAdd = userService.getUserByEmail(userBudgetAccessDto.userEmail());
        if (userToAdd == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (!budgetToAddUserTo.getAuthor().getUserId().equals(authUser.userId())) {
            throw new IllegalArgumentException("User is not authorized to modify this budget");
        }

        if (budgetToAddUserTo.getAuthor().getEmail().equals(userBudgetAccessDto.userEmail())) {
            throw new IllegalArgumentException("User is author");
        }

        if (!budgetService.checkUserCanMakeChanges(authUser, budgetToAddUserTo.getBudgetId())) {
            throw new IllegalStateException("User does not have access to modify this budget");
        }

        Optional<UserBudgetAccessEntity> existingAccess = userBudgetAccessRepository
                .findUserBudgetAccessEntityByBudgetIdAndUser_UserId(budgetToAddUserTo.getBudgetId(), authUser.userId());

        if (existingAccess.isPresent()) {
            throw new IllegalStateException("User already has access");
        }

        String role = userBudgetAccessDto.role().toLowerCase();
        if (!List.of("viewer", "editor").contains(role)) {
            throw new IllegalArgumentException("Invalid role: " + userBudgetAccessDto.role());
        }

        UserBudgetAccessEntity userBudgetAccessEntity = userBudgetAccessMapper.toEntity(userBudgetAccessDto);
        userBudgetAccessEntity.setUser(userMapper.toEntity(userToAdd));
        userBudgetAccessEntity = userBudgetAccessRepository.save(userBudgetAccessEntity);

        return userBudgetAccessMapper.toDto(userBudgetAccessEntity);
    }


    public List<UserBudgetAccessDto> getUsersWithAccessToBudget(Long budgetId) {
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
                return true;
            }
        }
        return false;
    }


    public List<String> getEditorEmailsByBudgetId(Long budgetId) {
        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndRole(budgetId, "editor");
        return userBudgetAccessEntities == null ?
                Collections.emptyList() :
                userBudgetAccessEntities.stream()
                        .map(UserBudgetAccessEntity::getUser)
                        .map(UserEntity::getEmail)
                        .collect(Collectors.toList());
    }


}
