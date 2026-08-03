package com.lms.backend.student.specification;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.lms.backend.student.entity.Student;
import com.lms.backend.student.entity.StudentStatus;

import jakarta.persistence.criteria.JoinType;

public final class StudentSpecification {

    private StudentSpecification() {
    }

    public static Specification<Student> withFilters(
            String firstName,
            String lastName,
            String email,
            Long batchId,
            StudentStatus status) {

        return Specification.allOf(
                containsIgnoreCase("firstName", firstName),
                containsIgnoreCase("lastName", lastName),
                containsIgnoreCase("email", email),
                hasBatchId(batchId),
                hasStatus(status),
                fetchBatch());
    }

    private static Specification<Student> containsIgnoreCase(String fieldName, String value) {
        return (root, query, criteriaBuilder) -> {
            if (!hasText(value)) {
                return null;
            }

            String pattern = "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
            return criteriaBuilder.like(criteriaBuilder.lower(root.get(fieldName)), pattern);
        };
    }

    private static Specification<Student> hasBatchId(Long batchId) {
        return (root, query, criteriaBuilder) -> batchId == null
                ? null
                : criteriaBuilder.equal(root.get("batch").get("id"), batchId);
    }

    private static Specification<Student> hasStatus(StudentStatus status) {
        return (root, query, criteriaBuilder) -> status == null
                ? null
                : criteriaBuilder.equal(root.get("status"), status);
    }

    private static Specification<Student> fetchBatch() {
        return (root, query, criteriaBuilder) -> {
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("batch", JoinType.LEFT);
                query.distinct(true);
            }
            return null;
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
