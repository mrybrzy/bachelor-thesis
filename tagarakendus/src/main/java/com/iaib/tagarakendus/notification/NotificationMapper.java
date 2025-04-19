package com.iaib.tagarakendus.notification;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface NotificationMapper {
    @Mapping(source = "recipient.email", target = "recipientEmail")
    @Mapping(source = "actionUser.email", target = "actionUserEmail")
    @Mapping(source = "user.email", target = "userEmail")
    NotificationDto toDto(NotificationEntity notificationEntity);

    List<NotificationDto> toDtoList(List<NotificationEntity> notificationEntities);

    NotificationEntity toEntity(NotificationDto notificationDto);
}
