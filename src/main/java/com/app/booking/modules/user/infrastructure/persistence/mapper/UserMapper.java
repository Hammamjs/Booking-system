package com.app.booking.modules.user.infrastructure.persistence.mapper;

import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.infrastructure.persistence.entity.UserJpaEntity;

public class UserMapper {
    public static User toDomain(UserJpaEntity entity) {
        User user = new User();

        user.setId(entity.getId());
        user.setUsername(entity.getUsername());
        user.setEmail(entity.getEmail());
        user.setRole(entity.getRole());
        user.setPasswordHash(entity.getPasswordHash());
        user.setDeleted(entity.isDeleted());
        user.setDeletedAt(entity.getDeletedAt());
        user.setCreatedAt(entity.getCreatedAt());
        user.setUpdatedAt(entity.getUpdatedAt());

        return user;
    }

    public static UserJpaEntity tojPA(User user) {
        UserJpaEntity entity = new UserJpaEntity();

        entity.setId(user.getId());
        entity.setUsername(user.getUsername());
        entity.setEmail(user.getEmail());
        entity.setRole(user.getRole());
        entity.setDeleted(user.isDeleted());
        entity.setDeletedAt(entity.getDeletedAt());

        return entity;
    }
}
