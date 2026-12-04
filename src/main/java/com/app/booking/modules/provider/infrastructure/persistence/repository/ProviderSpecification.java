package com.app.booking.modules.provider.infrastructure.persistence.repository;

import com.app.booking.modules.provider.domain.model.ProviderSearchCriteria;
import com.app.booking.modules.provider.infrastructure.persistence.entity.ProviderJpaEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class ProviderSpecification {
    public static Specification<ProviderJpaEntity> search(ProviderSearchCriteria criteria) {
        Specification<ProviderJpaEntity> spec = (root, query, cb) -> cb.conjunction();

        if (criteria == null) {
            return spec;
        }

        if (criteria.query() != null && !criteria.query().isBlank()) {
            String pattern = "%" + criteria.query().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and(
                    (root, query, cb) -> cb.or(
                            cb.like(cb.lower(root.get("title")), pattern),
                            cb.like(cb.lower(root.get("description")), pattern),
                            cb.like(cb.lower(root.get("contactEmail")), pattern)
                    )
            );
        }

        return spec;
    }
}
