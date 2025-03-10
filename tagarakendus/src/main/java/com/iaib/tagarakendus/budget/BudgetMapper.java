package com.iaib.tagarakendus.budget;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BudgetMapper {
    BudgetDto toDto(BudgetEntity budgetEntity);

    List<BudgetDto> toDtoList(List<BudgetEntity> budgetEntities);

    BudgetEntity toEntity(BudgetDto budgetDto);
}
