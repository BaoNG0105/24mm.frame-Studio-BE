package com.studio24mm.mapper;

import com.studio24mm.dto.response.UserListItemResponse;
import com.studio24mm.dto.response.UserProfileResponse;
import com.studio24mm.dto.response.UserResponse;
import com.studio24mm.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole());
    }

    public UserListItemResponse toListItemResponse(User user) {
        return new UserListItemResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAvatarUrl(),
                user.getRole(),
                user.isEnabled());
    }

    public UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getGender(),
                user.getDob(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getAvatarUrl(),
                user.getRole(),
                user.isEnabled());
    }
}
