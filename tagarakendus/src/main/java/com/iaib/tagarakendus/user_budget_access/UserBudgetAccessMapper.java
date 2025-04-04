package com.iaib.tagarakendus.user_budget_access;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserBudgetAccessMapper {
    UserBudgetAccessDto toDto(UserBudgetAccessEntity userBudgetAccessEntity);

    List<UserBudgetAccessEntity> toDtoList(List<UserBudgetAccessEntity> userBudgetAccessEntities);

    UserBudgetAccessEntity toEntity(UserBudgetAccessDto userBudgetAccessDto);
}