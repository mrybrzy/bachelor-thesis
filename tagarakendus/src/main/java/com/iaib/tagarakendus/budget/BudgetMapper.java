package com.iaib.tagarakendus.budget;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BudgetMapper {
    @Mapping(source = "author.email", target = "authorEmail")
    BudgetDto toDto(BudgetEntity budgetEntity);

    List<BudgetDto> toDtoList(List<BudgetEntity> budgetEntities);

    BudgetEntity toEntity(BudgetDto budgetDto);
}
