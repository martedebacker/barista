package com.example.baristajob.repository.spec;

import com.example.baristajob.model.Opleiding;
import org.springframework.data.jpa.domain.Specification;

public final class OpleidingSpecifications {

    private OpleidingSpecifications() {
    }

    public static Specification<Opleiding> heeftVestiging(Long vestigingId) {
        if (vestigingId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            query.distinct(true);
            return cb.equal(root.join("vestigingen").get("id"), vestigingId);
        };
    }

    public static Specification<Opleiding> titelBevat(String titel) {
        if (titel == null || titel.isBlank()) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("titel")), "%" + titel.toLowerCase() + "%");
    }
}
