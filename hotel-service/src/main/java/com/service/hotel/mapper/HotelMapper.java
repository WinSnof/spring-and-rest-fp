package com.service.hotel.mapper;

import com.service.hotel.dto.CreateHotelRequest;
import com.service.hotel.dto.HotelDto;
import com.service.hotel.entity.HotelEntity;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface HotelMapper {
    
    HotelDto toDto(HotelEntity hotelEntity);
    HotelEntity toEntity(CreateHotelRequest request);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roomEntities", ignore = true)
    void updateEntityFromDto(CreateHotelRequest dto, @MappingTarget HotelEntity entity);
}

