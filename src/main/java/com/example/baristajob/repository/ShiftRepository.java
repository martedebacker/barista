package com.example.baristajob.repository;

import com.example.baristajob.model.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long>, JpaSpecificationExecutor<Shift> {

    List<Shift> findByStad_IdAndDatumBetweenOrderByDatumAscStartUurAsc(Long vestigingId, LocalDate van, LocalDate tot);

    List<Shift> findByBarista_IdOrderByDatumAscStartUurAsc(Long baristaId);

    int countByBarista_Id(Long baristaId);

    List<Shift> findByBarista_IdAndDatum(Long baristaId, LocalDate datum);

    List<Shift> findByBarista_IdAndDatumBetween(Long baristaId, LocalDate van, LocalDate tot);
}