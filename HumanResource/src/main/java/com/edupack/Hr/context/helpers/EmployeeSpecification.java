package com.edupack.Hr.context.helpers;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.Map;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Hr.context.helpers
 * @DATE : 09/08/2025-21:41
 */
// ======================================================================
// 3. Specification: The core logic for building the dynamic JPA query.
//    This class allows you to translate filter keys into JPA criteria.
// ======================================================================
public class EmployeeSpecification implements Specification<HumanResourceEmployee> {

    private final String searchQuery;
    private final Map<String, String> filters;

    public EmployeeSpecification(String searchQuery, Map<String, String> filters) {
        this.searchQuery = searchQuery;
        this.filters = filters;
    }

    @Override
    public Predicate toPredicate(Root<HumanResourceEmployee> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        Predicate predicate = cb.conjunction();

        // 1. Handle a global search query
        if (searchQuery != null && !searchQuery.isEmpty()) {
            String likePattern = "%" + searchQuery.toLowerCase() + "%";
            Predicate searchPredicate = cb.or(
                    cb.like(cb.lower(root.get("firstname")), likePattern),
                    cb.like(cb.lower(root.get("lastname")), likePattern),
                    cb.like(cb.lower(root.get("ecnumber")), likePattern),
                    cb.like(cb.lower(root.get("email")), likePattern)
            );
            predicate = cb.and(predicate, searchPredicate);
        }

        // 2. Handle dynamic deep filters from the frontend
        Predicate finalPredicate = predicate;
        filters.forEach((key, value) -> {
            // Exclude the search query, page, size, and sort parameters
            if (!key.equals("searchQuery") && !key.equals("page") && !key.equals("size") && !key.equals("sort")) {
                if (key.contains(".")) {
                    // This is a "deep filter" for a relationship (e.g., "department.name")
                    String[] parts = key.split("\\.");
                    String associationPath = parts[0];
                    String property = parts[1];

                    // Safely navigate the nested path to the correct property
                    Join<?, ?> join = root.join(associationPath, JoinType.LEFT);
                    finalPredicate.getExpressions().add(cb.equal(join.get(property), value));
                } else {
                    // This is a simple, direct property filter (e.g., "employmentStatus")
                    finalPredicate.getExpressions().add(cb.equal(root.get(key), value));
                }
            }
        });

        return predicate;
    }
}