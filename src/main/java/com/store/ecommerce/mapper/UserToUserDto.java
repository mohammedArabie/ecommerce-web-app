package com.store.ecommerce.mapper;

import com.store.ecommerce.dto.UserDto;
import com.store.ecommerce.entity.User;

public class UserToUserDto {
    public static UserDto toUserDto(User entity){
        UserDto dto = new UserDto(
                entity.getFirstName(),
                entity.getLastName(),
                entity.getAddress(),
                entity.getPhone(),
                entity.getRole(),
                entity.getUserId()
        );

        return dto;
    }
}
