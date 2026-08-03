package com.example.baristajob.repository;

import com.example.baristajob.model.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long> {

    List<Shift> findByStad_IdAndDatumBetweenOrderByDatumAscStartUurAsc(Long vestigingId, LocalDate van, LocalDate tot);
}