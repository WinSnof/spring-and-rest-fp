package com.service.booking.mapper;

import com.service.booking.dto.UpdateUserRequest;
import com.service.booking.dto.UserDto;
import com.service.booking.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    UserDto toDto(User user);

    @Mapping(target = "password", ignore = true)
    void updateEntityFromDto(UpdateUserRequest dto, @MappingTarget User entity);
}
