package com.iaib.tagarakendus.saving;


import com.iaib.tagarakendus.expense.SavingEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SavingMapper {
    SavingDto toDto(SavingEntity SavingEntity);

    List<SavingDto> toDtoList(List<SavingEntity> SavingEntities);

    SavingEntity toEntity(SavingDto SavingDto);
}

