package org.manulife.studentportal.mapper;

import org.manulife.studentportal.dto.user.CreateUserResponse;
import org.manulife.studentportal.dto.user.UserResponse;
import org.manulife.studentportal.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .build();
    }

}
