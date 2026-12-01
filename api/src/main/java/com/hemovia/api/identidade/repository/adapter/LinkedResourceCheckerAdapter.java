package com.hemovia.api.identidade.repository.adapter;

import com.hemovia.api.identidade.repository.port.LinkedResourceChecker;
import com.hemovia.api.rede.model.contrato.RedeDeAtendimento;

import com.hemovia.api.expedicao.model.contrato.ConsultaDeTransportes;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/*
Confere nos repositórios existentes se o hospital, hemocentro ou veículo do vínculo realmente existe.
*/
@Component
public class LinkedResourceCheckerAdapter implements LinkedResourceChecker {

    private final RedeDeAtendimento hospitals;
    private final RedeDeAtendimento bloodCenters;
    private final ConsultaDeTransportes vehicles;

    public LinkedResourceCheckerAdapter(RedeDeAtendimento hospitals, RedeDeAtendimento bloodCenters,
                                        ConsultaDeTransportes vehicles) {
        this.hospitals = hospitals;
        this.bloodCenters = bloodCenters;
        this.vehicles = vehicles;
    }

    @Override
    public boolean hospitalExists(UUID id) {
        return hospitals.hospitalExiste(id);
    }

    @Override
    @Transactional
    public boolean bloodCenterExists(UUID id) {
        return bloodCenters.hemocentroAtivo(id).isPresent();
    }

    @Override
    public boolean vehicleExists(UUID id) {
        return vehicles.veiculoExiste(id);
    }
}
