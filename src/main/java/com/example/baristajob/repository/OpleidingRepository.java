package com.example.baristajob.repository;

import com.example.baristajob.model.Opleiding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OpleidingRepository extends JpaRepository<Opleiding, Long>, JpaSpecificationExecutor<Opleiding> {
}