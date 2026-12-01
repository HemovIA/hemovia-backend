package com.hemovia.api.requisicoes.repository.port;

import com.hemovia.api.requisicoes.dto.internal.RequestQuery;
import com.hemovia.api.identidade.model.AuthenticatedUser;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;
import org.springframework.data.domain.Page;
import java.util.UUID;

public interface BloodRequestQueryStore {
    Page<BloodRequest> find(RequestQuery query, AuthenticatedUser user, int page, int size);
}
