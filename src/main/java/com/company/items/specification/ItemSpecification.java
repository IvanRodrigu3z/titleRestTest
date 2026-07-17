package com.company.items.specification;

import com.company.items.model.entity.Item;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class ItemSpecification {

    private ItemSpecification() {
    }

    public static Specification<Item> withFilters(String title, String description) {
        return Specification
                .where(titleContains(title))
                .and(descriptionContains(description));
    }

    public static Specification<Item> titleContains(String title) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(title)) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
        };
    }

    public static Specification<Item> descriptionContains(String description) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(description)) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("description")), "%" + description.toLowerCase() + "%");
        };
    }
}
