package com.iaib.tagarakendus.notification;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface NotificationMapper {
    @Mapping(source = "recipient", target = "recipient")
    @Mapping(source = "actionUser", target = "actionUser")
    @Mapping(source = "user", target = "user")
    @Mapping(source = "budget", target = "budget")
    NotificationDto toDto(NotificationEntity notificationEntity);

    List<NotificationDto> toDtoList(List<NotificationEntity> notificationEntities);

    NotificationEntity toEntity(NotificationDto notificationDto);
}
