package com.app.booking.modules.user.infrastructure.persistence.repository;

import com.app.booking.modules.user.domain.model.UserSearchCriteria;
import com.app.booking.modules.user.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class UserSpecification {

    public static Specification<UserJpaEntity> isNotDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("isDeleted"));
    }

    public static Specification<UserJpaEntity> search(
            UserSearchCriteria criteria
    ) {

        Specification<UserJpaEntity> spec = criteria.deleted() == null ?
                isNotDeleted()
                : (root, query, cb) -> cb.conjunction();


        if (criteria.deleted() != null) {
            spec = spec.and(
                    (root, query, cb) -> cb.equal(root.get("isDeleted"), criteria.deleted())
            );
        }

        if (criteria.query() != null && !criteria.query().isBlank()) {
            String search = "%" + criteria.query().toLowerCase(Locale.ROOT) + "%";

            spec = spec.and(
                    (root, query, cb) -> cb.or(
                            cb.like(cb.lower(root.get("username")), search),
                            cb.like(cb.lower(root.get("email")), search)

                    )
            );
        }


        return spec;
    }
}
