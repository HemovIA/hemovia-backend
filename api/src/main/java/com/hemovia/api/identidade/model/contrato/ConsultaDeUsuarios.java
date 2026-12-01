package com.hemovia.api.identidade.model.contrato;

import com.hemovia.api.identidade.model.entity.UserEntity;
import com.hemovia.api.identidade.model.enums.Role;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Contrato publicado pelo contexto Identidade e Acesso para consultar usuários e vínculos
public interface ConsultaDeUsuarios {

    Optional<UserEntity> usuario(UUID id);

    // Usuários ativos com o papel informado e vinculados ao veículo, em ordem de nome
    List<UserEntity> usuariosDoVeiculo(Role papel, UUID veiculoId);
}
