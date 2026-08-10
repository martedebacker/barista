package com.example.baristajob.repository;

import com.example.baristajob.model.Barista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface BaristaRepository extends JpaRepository<Barista, Long>, JpaSpecificationExecutor<Barista> {
    List<Barista> findByAchternaamAndVoornaam(String achternaam, String voornaam);

    List<Barista> findByVoornaam(String firstname);

    List<Barista> findByOpleidingen_Id(Long opleidingId);

    List<Barista> findByVestiging_IdOrderByAchternaamAscVoornaamAsc(Long vestigingId);

    Optional<Barista> findByGebruikersnaam(String gebruikersnaam);

    int countByVestiging_IdAndActiefTrue(Long vestigingId);

    Optional<Barista> findByEmail(String email);

    Optional<Barista> findByStudentennummer(String studentennummer);

    int countByVestiging_StadAndActiefTrue(String stad);
}