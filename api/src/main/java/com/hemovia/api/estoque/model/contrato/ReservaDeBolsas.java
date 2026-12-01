package com.hemovia.api.estoque.model.contrato;

import com.hemovia.api.estoque.model.domain.evento.ReservaConfirmada;

// Contrato publicado pelo contexto Estoque: Requisições pede a reserva das bolsas só por aqui
public interface ReservaDeBolsas {

    // Confirma a reserva integral pelo agregado Alocacao e publica ReservaConfirmada; sem estoque, nada é gravado
    ReservaConfirmada reservar(PedidoDeReserva pedido);
}
