package com.hemovia.api.rede.repository.adapter;

import com.hemovia.api.rede.model.contrato.RedeDeAtendimento;
import com.hemovia.api.rede.model.entity.BloodCenter;
import com.hemovia.api.rede.model.entity.Hospital;
import com.hemovia.api.rede.repository.jpa.BloodCenterRepository;
import com.hemovia.api.rede.repository.jpa.HospitalRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

// Implementa o contrato da Rede com as tabelas do próprio contexto
@Repository
public class RedeDeAtendimentoAdapter implements RedeDeAtendimento {
    private final BloodCenterRepository centers;
    private final HospitalRepository hospitals;

    public RedeDeAtendimentoAdapter(BloodCenterRepository centers, HospitalRepository hospitals) {
        this.centers = centers;
        this.hospitals = hospitals;
    }

    @Override
    public Optional<BloodCenter> hemocentroAtivo(UUID id) {
        return centers.findActiveForUse(id);
    }

    @Override
    public Optional<BloodCenter> hemocentroNaoExcluido(UUID id) {
        return centers.findByIdAndDeletedAtIsNull(id);
    }

    @Override
    public BloodCenter referenciaDoHemocentro(UUID id) {
        return centers.getReferenceById(id);
    }

    @Override
    public Optional<Hospital> hospital(UUID id) {
        return hospitals.findById(id);
    }

    @Override
    public boolean hospitalExiste(UUID id) {
        return hospitals.existsById(id);
    }

    @Override
    public Hospital referenciaDoHospital(UUID id) {
        return hospitals.getReferenceById(id);
    }
}
