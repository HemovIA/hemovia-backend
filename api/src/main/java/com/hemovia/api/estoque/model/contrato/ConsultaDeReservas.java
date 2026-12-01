package com.hemovia.api.estoque.model.contrato;

import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.AllocationItem;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.estoque.model.enums.AllocationStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Contrato publicado pelo contexto Estoque sobre alocações, reservas e bolsas
public interface ConsultaDeReservas {

    Optional<Allocation> alocacao(UUID id);

    Optional<UUID> requisicaoDaAlocacao(UUID alocacaoId);

    List<Allocation> alocacoesDaRequisicao(UUID requisicaoId);

    List<Allocation> alocacoesDoHemocentro(UUID hemocentroId, AllocationStatus estado);

    List<AllocationItem> itensDeReservaDaRequisicao(UUID requisicaoId);

    // Reservas ativas das bolsas informadas que pertencem a outra requisição
    long outrasReservasAtivas(List<UUID> bolsas, UUID requisicaoId);

    // Trava as bolsas em ordem estável para liberar ou expedir a reserva na mesma transação
    List<BloodBag> bloquearBolsas(List<UUID> ids);
}
