package com.hemovia.api.estoque.model.domain;

import com.hemovia.api.estoque.model.algorithm.priority.FefoInsertionOrder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/*
Agregado Alocação do contexto Estoque. A raiz é o único ponto de alteração:
ela confirma a seleção de todas as bolsas elegíveis, em ordem FEFO, ou rejeita a operação sem mudar nada.
*/
public final class Alocacao {

    private final UUID id;
    private final UUID requisicaoId;
    private final UUID hemocentroId;
    private final QuantidadeSolicitada quantidade;
    private final CriteriosDeSelecao criterios;
    private final List<ItemDeReserva> itens = new ArrayList<>();

    private Alocacao(UUID id, UUID requisicaoId, UUID hemocentroId, QuantidadeSolicitada quantidade,
                     CriteriosDeSelecao criterios) {
        this.id = Objects.requireNonNull(id, "id");
        this.requisicaoId = Objects.requireNonNull(requisicaoId, "requisicaoId");
        this.hemocentroId = Objects.requireNonNull(hemocentroId, "hemocentroId");
        this.quantidade = Objects.requireNonNull(quantidade, "quantidade");
        this.criterios = Objects.requireNonNull(criterios, "criterios");
    }

    // Uma alocação nasce pendente, sem itens de reserva
    public static Alocacao nova(UUID id, UUID requisicaoId, UUID hemocentroId, QuantidadeSolicitada quantidade,
                                CriteriosDeSelecao criterios) {
        return new Alocacao(id, requisicaoId, hemocentroId, quantidade, criterios);
    }

    // Confirma a reserva com exatamente a quantidade solicitada, escolhendo as bolsas elegíveis que vencem primeiro
    public void confirmar(List<BolsaCandidata> candidatas) {
        if (confirmada()) {
            throw new AlocacaoInvalidaException("A alocação já foi confirmada.");
        }
        Objects.requireNonNull(candidatas, "candidatas");
        var vistas = new HashSet<UUID>();
        for (BolsaCandidata bolsa : candidatas) {
            if (!vistas.add(bolsa.id())) {
                throw new AlocacaoInvalidaException("A bolsa " + bolsa.id() + " aparece mais de uma vez.");
            }
        }
        var elegiveis = candidatas.stream()
                .filter(this::elegivel)
                .toList();
        elegiveis = FefoInsertionOrder.sort(elegiveis);
        if (elegiveis.size() < quantidade.valor()) {
            throw new EstoqueInsuficienteException(elegiveis.size(), quantidade.valor());
        }
        elegiveis.stream()
                .limit(quantidade.valor())
                .forEach(bolsa -> itens.add(new ItemDeReserva(UUID.randomUUID(), bolsa.id())));
    }

    private boolean elegivel(BolsaCandidata bolsa) {
        return bolsa.disponivel()
                && bolsa.hemocentroId().equals(hemocentroId)
                && bolsa.hemocomponente() == criterios.hemocomponente()
                && !bolsa.validade().vencidaEm(criterios.dataDeReferencia())
                && bolsa.tipo().podeDoarPara(criterios.tipoDoReceptor());
    }

    public boolean confirmada() {
        return !itens.isEmpty();
    }

    public List<ItemDeReserva> itensDeReserva() {
        return Collections.unmodifiableList(itens);
    }

    public List<UUID> bolsasReservadas() {
        return itens.stream().map(ItemDeReserva::bolsaId).toList();
    }

    public UUID id() {
        return id;
    }

    public UUID requisicaoId() {
        return requisicaoId;
    }

    public UUID hemocentroId() {
        return hemocentroId;
    }

    public QuantidadeSolicitada quantidade() {
        return quantidade;
    }

    public CriteriosDeSelecao criterios() {
        return criterios;
    }
}
