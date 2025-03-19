package com.iaib.tagarakendus.expense;


import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ExpenseMapper {
    ExpenseDto toDto(ExpenseEntity expenseEntity);

    List<ExpenseDto> toDtoList(List<ExpenseEntity> expenseEntities);

    ExpenseEntity toEntity(ExpenseDto expenseDto);
}

