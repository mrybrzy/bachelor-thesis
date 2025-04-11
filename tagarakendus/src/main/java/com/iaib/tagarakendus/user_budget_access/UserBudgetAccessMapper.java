package com.iaib.tagarakendus.user_budget_access;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserBudgetAccessMapper {
    @Mapping(source = "user.email", target = "userEmail")
    UserBudgetAccessDto toDto(UserBudgetAccessEntity userBudgetAccessEntity);

    List<UserBudgetAccessDto> toDtoList(List<UserBudgetAccessEntity> userBudgetAccessEntities);

    UserBudgetAccessEntity toEntity(UserBudgetAccessDto userBudgetAccessDto);
}