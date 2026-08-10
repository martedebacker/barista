package com.example.baristajob.repository;

import com.example.baristajob.model.Vestiging;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VestigingRepository extends JpaRepository<Vestiging, Long> {

    @Query("select distinct v.stad from Vestiging v order by v.stad")
    List<String> findDistinctSteden();

    boolean existsByNaamIgnoreCaseAndStadIgnoreCase(String naam, String stad);
}