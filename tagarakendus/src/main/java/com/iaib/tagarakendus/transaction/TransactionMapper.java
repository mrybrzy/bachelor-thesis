package com.iaib.tagarakendus.transaction;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransactionMapper {
    @Mapping(source = "user.email", target = "userEmail")
    TransactionDto toDto(TransactionEntity transactionEntity);

    List<TransactionDto> toDtoList(List<TransactionEntity> transactionEntities);

    TransactionEntity toEntity(TransactionDto transactionDto);
}

