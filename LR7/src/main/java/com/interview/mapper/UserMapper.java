package com.interview.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.interview.entity.User;
import com.interview.model.UserResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {
    UserResponse toUserResponse(User user);

    @Mapping(target = "role", ignore = true)
    List<UserResponse> toUserResponseList(List<User> users);
}
