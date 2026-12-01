package com.hemovia.api.identidade.repository.adapter;

import com.hemovia.api.identidade.model.contrato.ConsultaDeUsuarios;
import com.hemovia.api.identidade.model.entity.UserEntity;
import com.hemovia.api.identidade.model.enums.Role;
import com.hemovia.api.identidade.repository.jpa.SpringDataUserRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Implementa o contrato de Identidade com a tabela de usuários do próprio contexto
@Repository
public class ConsultaDeUsuariosAdapter implements ConsultaDeUsuarios {
    private final SpringDataUserRepository users;

    public ConsultaDeUsuariosAdapter(SpringDataUserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<UserEntity> usuario(UUID id) {
        return users.findById(id);
    }

    @Override
    public List<UserEntity> usuariosDoVeiculo(Role papel, UUID veiculoId) {
        return users.findByRoleAndVehicleIdAndActiveTrueOrderByName(papel, veiculoId);
    }
}
