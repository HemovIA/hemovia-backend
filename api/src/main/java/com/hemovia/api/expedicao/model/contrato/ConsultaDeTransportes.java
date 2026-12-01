package com.hemovia.api.expedicao.model.contrato;

import com.hemovia.api.expedicao.model.entity.Transport;

import java.util.Optional;
import java.util.UUID;

// Contrato publicado pelo contexto Expedição sobre transportes e veículos
public interface ConsultaDeTransportes {

    long transportesEmTransitoDaRequisicao(UUID requisicaoId);

    Optional<Transport> transporteDaAlocacao(UUID alocacaoId);

    boolean veiculoExiste(UUID veiculoId);
}
