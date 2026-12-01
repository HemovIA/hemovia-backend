package com.hemovia.api.requisicoes.repository.adapter;

import com.hemovia.api.requisicoes.dto.internal.NewBloodRequest;
import com.hemovia.api.requisicoes.repository.port.BloodRequestStore;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;
import com.hemovia.api.requisicoes.repository.jpa.BloodRequestRepository;
import com.hemovia.api.rede.repository.jpa.HospitalRepository;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class BloodRequestStoreAdapter implements BloodRequestStore {
    private final BloodRequestRepository requests;
    private final HospitalRepository hospitals;

    public BloodRequestStoreAdapter(BloodRequestRepository requests, HospitalRepository hospitals) {
        this.requests = requests;
        this.hospitals = hospitals;
    }

    @Override
    public UUID save(NewBloodRequest input) {
        BloodRequest request = new BloodRequest();
        request.setHospital(hospitals.getReferenceById(input.hospitalId()));
        request.setBloodType(input.bloodType());
        request.setRhFactor(input.rhFactor());
        request.setComponent(input.component());
        request.setQuantity(input.quantity());
        request.setPriority(input.priority());
        request.setDeliveryDeadline(input.deliveryDeadline());
        return requests.saveAndFlush(request).getId();
    }
}
