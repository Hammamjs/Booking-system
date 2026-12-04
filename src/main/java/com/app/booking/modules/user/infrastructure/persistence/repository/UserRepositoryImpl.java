package com.app.booking.modules.user.infrastructure.persistence.repository;

import com.app.booking.core.domain.pagination.PaginationRequest;
import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.core.infrastructure.persistence.mapper.JpaPaginationMapper;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.model.UserSearchCriteria;
import com.app.booking.modules.user.domain.repository.UserRepository;
import com.app.booking.modules.user.infrastructure.persistence.entity.UserJpaEntity;
import com.app.booking.modules.user.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {
    private static final Map<String, String> ALLOWED_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "updatedAt", "updatedAt",
            "email", "email",
            "deletedAt", "deletedAt",
            "role", "role",
            "username", "username"
    );
    private final UserJpaRepository repo;

    @Override
    public User save(User user) {
        UserJpaEntity entity = UserMapper.tojPA(user);
        UserJpaEntity savedUser = this.repo.save(entity);
        return UserMapper.toDomain(savedUser);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repo.findByEmail(email).map(UserMapper::toDomain);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return repo.findById(id).map(UserMapper::toDomain);
    }

    @Override
    public PaginationResult<User> findAll(
            UserSearchCriteria criteria,
            PaginationRequest pagination
    ) {
        var specification = UserSpecification.search(criteria);
        var pageable = JpaPaginationMapper.toPageable(pagination, ALLOWED_SORT_FIELDS);

        var result = this.repo.findAll(
                specification,
                pageable
        );

        return JpaPaginationMapper.toResult(result, UserMapper::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        this.repo.deleteUserById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return this.repo.existsByEmail(email);
    }

}
