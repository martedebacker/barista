package com.example.baristajob.repository.spec;

import com.example.baristajob.model.Shift;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class ShiftSpecifications {

    private ShiftSpecifications() {
    }

    public static Specification<Shift> heeftVestiging(Long vestigingId) {
        if (vestigingId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("stad").get("id"), vestigingId);
    }

    public static Specification<Shift> heeftBarista(Long baristaId) {
        if (baristaId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("barista").get("id"), baristaId);
    }

    public static Specification<Shift> onbezet() {
        return (root, query, cb) -> cb.isNull(root.get("barista"));
    }

    public static Specification<Shift> tussenData(LocalDate van, LocalDate tot) {
        if (van == null && tot == null) {
            return Specification.unrestricted();
        }
        if (van != null && tot != null) {
            return (root, query, cb) -> cb.between(root.get("datum"), van, tot);
        }
        if (van != null) {
            return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("datum"), van);
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("datum"), tot);
    }
}
