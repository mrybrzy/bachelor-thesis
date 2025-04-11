package com.iaib.tagarakendus.user_budget_access;


import com.iaib.tagarakendus.budget.*;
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


    public UserBudgetAccessDto createUserBudgetAccess(UserBudgetAccessDto userBudgetAccessDto) {
        String userEmail = userService.getAuthenticatedUserEmail();

        BudgetEntity budgetToAddUserTo = budgetRepository.findById(userBudgetAccessDto.budgetId())
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));


        if (budgetToAddUserTo.getAuthor().equals(userBudgetAccessDto.userEmail())) {
            throw new IllegalArgumentException("User is author");
        }

        if (!budgetService.checkUserCanMakeChanges(userEmail, budgetToAddUserTo.getBudgetId())) {
            throw new IllegalStateException("User does not have access to modify this budget");
        }

        Optional<UserBudgetAccessEntity> existingAccess = userBudgetAccessRepository
                .findUserBudgetAccessEntityByBudgetIdAndUserEmail(budgetToAddUserTo.getBudgetId(), userBudgetAccessDto.userEmail());

        if (existingAccess.isPresent()) {
            throw new IllegalStateException("User already has access");
        }

        String role = userBudgetAccessDto.role().toLowerCase();
        if (!List.of("viewer", "editor").contains(role)) {
            throw new IllegalArgumentException("Invalid role: " + userBudgetAccessDto.role());
        }

        UserBudgetAccessEntity userBudgetAccessEntity = userBudgetAccessMapper.toEntity(userBudgetAccessDto);
        userBudgetAccessEntity = userBudgetAccessRepository.save(userBudgetAccessEntity);

        return userBudgetAccessMapper.toDto(userBudgetAccessEntity);
    }


    public List<UserBudgetAccessDto> getUsersWithAccessToBudget(Long budgetId) {
        return userBudgetAccessMapper.toDtoList(userBudgetAccessRepository.findAllByBudgetId(budgetId));
    }

    public List<BudgetDto> searchWithAccess(String budgetType, Long categoryId, LocalDate startDate, LocalDate endDate) {
        BudgetService.SearchParams params = budgetService.setSearchParameters(budgetType, startDate, endDate);

        String user = params.user();
        LocalDate start = params.startDate();
        LocalDate end = params.endDate();
        Sort sort = params.sort();

        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntityByUserEmail(user);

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
        String userEmail = userService.getAuthenticatedUserEmail();

        Optional<UserBudgetAccessEntity> userBudgetAccessEntity = userBudgetAccessRepository.findById(userBudgetAccessId);
        if (!userBudgetAccessEntity.isPresent()) {
            throw new IllegalArgumentException("Access not found");
        }
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(userBudgetAccessEntity.get().getBudgetId());
        if (budgetService.checkUserCanMakeChanges(userEmail, budgetEntity.get().getBudgetId())) {
            userBudgetAccessRepository.deleteById(userBudgetAccessId);
            return true;

        }
        return false;
    }


    public List<String> getEditorsByBudgetId(Long budgetId) {
        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndRole(budgetId, "editor");
        return userBudgetAccessEntities.stream()
                .map(UserBudgetAccessEntity::getUserEmail)
                .collect(Collectors.toList());
    }

}
