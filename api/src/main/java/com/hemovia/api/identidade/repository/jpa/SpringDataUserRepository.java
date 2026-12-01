package com.hemovia.api.identidade.repository.jpa;

import com.hemovia.api.identidade.model.enums.Role;
import com.hemovia.api.identidade.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/*
Consultas prontas do Spring Data para a tabela de usuários.
*/
public interface SpringDataUserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findByCpf(String cpf);

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    boolean existsByRole(Role role);
    java.util.List<UserEntity> findByRoleAndVehicleIdAndActiveTrueOrderByName(com.hemovia.api.identidade.model.enums.Role role, UUID vehicleId);
}
