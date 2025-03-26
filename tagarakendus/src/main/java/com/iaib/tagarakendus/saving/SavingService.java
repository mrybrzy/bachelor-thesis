package com.iaib.tagarakendus.saving;

import com.iaib.tagarakendus.budget.BudgetRepository;
import com.iaib.tagarakendus.expense.SavingEntity;
import com.iaib.tagarakendus.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SavingService {

    private final SavingRepository savingRepository;
    private final SavingMapper savingMapper;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;

    public SavingDto createSaving(SavingDto SavingDto) {
        if (!userRepository.findByEmail(SavingDto.userEmail()).isPresent()) {
            throw new IllegalArgumentException("No such user");
        }
        if (!budgetRepository.findById(SavingDto.budgetId()).isPresent()) {
            throw new IllegalArgumentException("No such budget");
        }
        if (!(SavingDto.amount().compareTo(BigDecimal.ZERO) > 0)) {
            throw new IllegalArgumentException("Invalid amount");
        }
        SavingEntity SavingEntity = savingMapper.toEntity(SavingDto);
        SavingEntity = savingRepository.save(SavingEntity);
        return savingMapper.toDto(SavingEntity);
    }

    public List<SavingDto> getSavingsByBudgetId(Long budgetId) {
        return savingMapper.toDtoList(savingRepository.findByBudgetId(budgetId));
    }
}
