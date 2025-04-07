package com.iaib.tagarakendus.user_budget_access;


import com.iaib.tagarakendus.budget.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserBudgetAccessService {
    private final BudgetRepository budgetRepository;
    private final UserBudgetAccessRepository userBudgetAccessRepository;
    private final UserBudgetAccessMapper userBudgetAccessMapper;
    private final BudgetMapper budgetMapper;
    private final BudgetService budgetService;

    public UserBudgetAccessDto createUserBudgetAccess(UserBudgetAccessDto userBudgetAccessDto) {
        String userEmail = getAuthenticatedUserEmail();
        BudgetEntity budgetToAddUserTo = budgetRepository.findById(userBudgetAccessDto.budgetId()).orElse(null);
        if (budgetToAddUserTo == null) {
            throw new RuntimeException("Budget not found");
        }
        if (!budgetToAddUserTo.getAuthor().equals(userEmail)) {
            throw new RuntimeException("User is not authorized to modify this budget");
        }

        Optional<UserBudgetAccessEntity> en = userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndUserEmail(budgetToAddUserTo.getBudgetId(), userEmail); //todo does not work!!!!
        System.out.println("getting access " + en);
        if (userBudgetAccessRepository.findUserBudgetAccessEntityByBudgetIdAndUserEmail(budgetToAddUserTo.getBudgetId(), userEmail).isPresent()) {
            throw new RuntimeException("User already exists");
        }
        if (!List.of("viewer", "editor").contains(userBudgetAccessDto.role().toLowerCase())) {
            throw new RuntimeException("Invalid role: " + userBudgetAccessDto.role());
        }
        UserBudgetAccessEntity userBudgetAccessEntity = userBudgetAccessMapper.toEntity(userBudgetAccessDto);
        userBudgetAccessEntity = userBudgetAccessRepository.save(userBudgetAccessEntity);

        return userBudgetAccessMapper.toDto(userBudgetAccessEntity);
    }


    private String getAuthenticatedUserEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }

    public List<UserBudgetAccessDto> getUsersWithAccessToBudget(Long budgetId) {
        return userBudgetAccessMapper.toDtoList(userBudgetAccessRepository.findAllByBudgetId(budgetId));
    }

    public List<BudgetDto> getBudgetsWithUserAccessByUserEmailAndTypeExpense(String userEmail) {
        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntityByUserEmail(userEmail);
        List<BudgetEntity> budgetEntities = new ArrayList<>();

        for (UserBudgetAccessEntity userBudgetAccessEntity : userBudgetAccessEntities) {
            budgetRepository.findById(userBudgetAccessEntity.getBudgetId()).ifPresent(budgetEntity -> {
                if ("expense".equals(budgetEntity.getBudgetType())) {
                    budgetService.calculateBudgetEntity(budgetEntity);
                    budgetEntities.add(budgetEntity);
                }
            });
        }
        return budgetMapper.toDtoList(budgetEntities);
    }

    public List<BudgetDto> getBudgetsWithUserAccessByUserEmailAndTypeSaving(String userEmail) {
        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findUserBudgetAccessEntityByUserEmail(userEmail);
        List<BudgetEntity> budgetEntities = new ArrayList<>();

        for (UserBudgetAccessEntity userBudgetAccessEntity : userBudgetAccessEntities) {
            budgetRepository.findById(userBudgetAccessEntity.getBudgetId()).ifPresent(budgetEntity -> {
                if ("saving".equals(budgetEntity.getBudgetType())) {
                    budgetService.calculateBudgetEntity(budgetEntity);
                    budgetEntities.add(budgetEntity);
                }
            });
        }


        return budgetMapper.toDtoList(budgetEntities);
    }


    public List<BudgetDto> getAuthorBudgetsWithAnyAccesses(String userEmail) {
        List<UserBudgetAccessEntity> userBudgetAccessEntities = userBudgetAccessRepository.findAll();

        List<BudgetEntity> budgetEntities = userBudgetAccessEntities.stream()
                .map(access -> budgetRepository.findById(access.getBudgetId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(budgetEntity -> budgetEntity.getAuthor().equals(userEmail))
                .map(budgetEntity -> {
                    budgetService.calculateBudgetEntity(budgetEntity);
                    return budgetEntity;
                })
                .collect(Collectors.toList());

        return budgetEntities.stream()
                .map(budgetMapper::toDto)
                .collect(Collectors.toList());
    }


}
