package com.example.baristajob.repository.spec;

import com.example.baristajob.model.Barista;
import org.springframework.data.jpa.domain.Specification;

public final class BaristaSpecifications {

    private BaristaSpecifications() {
    }

    public static Specification<Barista> hasStad(String stad) {
        if (stad == null || stad.isBlank()) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("vestiging").get("stad"), stad);
    }

    public static Specification<Barista> isActief(Boolean actief) {
        if (actief == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("actief"), actief);
    }

    public static Specification<Barista> heeftOpleiding(Long opleidingId) {
        if (opleidingId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            query.distinct(true);
            return cb.equal(root.join("opleidingen").get("id"), opleidingId);
        };
    }
}