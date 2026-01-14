package com.service.hotel.mapper;

import com.service.hotel.dto.ConfirmAvailabilityRequest;
import com.service.hotel.entity.RoomBlockEntity;
import com.service.hotel.entity.RoomStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoomBlockMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "expiresAt", ignore = true)
    @Mapping(target = "room", ignore = true)
    @Mapping(target = "startDate", source = "request.startDate")
    @Mapping(target = "endDate", source = "request.endDate")
    @Mapping(target = "bookingId", source = "request.bookingId")
    @Mapping(target = "requestId", source = "request.requestId")
    @Mapping(target = "status", source = "roomStatus")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    RoomBlockEntity toEntity(ConfirmAvailabilityRequest request, RoomStatus roomStatus);
}
