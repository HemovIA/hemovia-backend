package com.hemovia.api.requisicoes.repository.port;

import com.hemovia.api.requisicoes.dto.internal.NewBloodRequest;
import java.util.UUID;

public interface BloodRequestStore {
    UUID save(NewBloodRequest request);
}
