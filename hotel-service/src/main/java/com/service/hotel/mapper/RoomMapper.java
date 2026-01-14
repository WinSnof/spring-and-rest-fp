package com.service.hotel.mapper;

import com.service.hotel.dto.CreateRoomRequest;
import com.service.hotel.dto.RoomDto;
import com.service.hotel.entity.RoomEntity;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoomMapper {
    
    @Mapping(source = "hotel.id", target = "hotelId")
    RoomDto toDto(RoomEntity roomEntity);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hotel", ignore = true)
    @Mapping(target = "timesBooked", constant = "0")
    @Mapping(target = "blocks", ignore = true)
    @Mapping(target = "version", ignore = true)
    RoomEntity toEntity(CreateRoomRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hotel", ignore = true)
    @Mapping(target = "timesBooked", ignore = true)
    @Mapping(target = "blocks", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntityFromDto(CreateRoomRequest dto, @MappingTarget RoomEntity entity);
}

