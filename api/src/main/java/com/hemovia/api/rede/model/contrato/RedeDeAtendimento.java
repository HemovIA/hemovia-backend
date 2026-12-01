package com.hemovia.api.rede.model.contrato;

import com.hemovia.api.rede.model.entity.BloodCenter;
import com.hemovia.api.rede.model.entity.Hospital;

import java.util.Optional;
import java.util.UUID;

// Contrato publicado pelo contexto Rede: outros contextos consultam hemocentros e hospitais só por aqui
public interface RedeDeAtendimento {

    // Hemocentro existente, não excluído e liberado para novas operações
    Optional<BloodCenter> hemocentroAtivo(UUID id);

    Optional<BloodCenter> hemocentroNaoExcluido(UUID id);

    BloodCenter referenciaDoHemocentro(UUID id);

    Optional<Hospital> hospital(UUID id);

    boolean hospitalExiste(UUID id);

    Hospital referenciaDoHospital(UUID id);
}
