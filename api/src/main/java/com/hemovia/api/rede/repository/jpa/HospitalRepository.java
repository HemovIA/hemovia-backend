package com.hemovia.api.rede.repository.jpa;

import com.hemovia.api.rede.model.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HospitalRepository extends JpaRepository<Hospital, UUID>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Hospital> {

}

