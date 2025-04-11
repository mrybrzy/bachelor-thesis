package com.iaib.tagarakendus.saving;

import com.iaib.tagarakendus.budget.BudgetEntity;
import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.budget.BudgetService;
import com.iaib.tagarakendus.expense.SavingEntity;
import com.iaib.tagarakendus.user.UserRepository;
import com.iaib.tagarakendus.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SavingService {
    private static final String SAVING = "saving";
    private final SavingRepository savingRepository;
    private final SavingMapper savingMapper;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;
    private final BudgetService budgetService;
    private final UserService userService;

    public SavingDto createSaving(SavingDto savingDto) {
        String authUser = userService.getAuthenticatedUserEmail();

        if (userRepository.findByEmail(savingDto.userEmail()).isEmpty()) {
            throw new IllegalArgumentException("No such user");
        }
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(savingDto.budgetId());
        if (budgetEntity.isEmpty()) {
            throw new IllegalArgumentException("No such budget");
        }
        if (!budgetService.checkUserCanMakeChanges(authUser, budgetEntity.get().getBudgetId())) {
            throw new IllegalArgumentException("No permission to make changes to this saving budget");
        }
        if (!budgetEntity.get().getBudgetType().equals(SAVING)) {
            throw new IllegalArgumentException("Invalid budget type");
        }
        if (!(savingDto.amount().compareTo(BigDecimal.ZERO) > 0)) {
            throw new IllegalArgumentException("Invalid amount");
        }
        SavingEntity savingEntity = savingMapper.toEntity(savingDto);
        savingEntity = savingRepository.save(savingEntity);
        return savingMapper.toDto(savingEntity);
    }

    public List<SavingDto> getSavingsByBudgetId(Long budgetId) {
        Optional<BudgetEntity> budgetEntity = budgetRepository.findById(budgetId);
        if (budgetEntity.isEmpty()) {
            throw new IllegalArgumentException("No such budget");
        }
        return savingMapper.toDtoList(savingRepository.findByBudgetId(budgetId));
    }

    public List<SavingDto> getSavingsByBudgetIdSortedByCreatedAt(Long budgetId) {
        Sort sort = Sort.by(Sort.Order.asc("createdAt"));
        return savingMapper.toDtoList(savingRepository.findSavingEntitiesByBudgetId(budgetId, sort));
    }
}
