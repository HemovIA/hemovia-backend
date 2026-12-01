package com.hemovia.api.expedicao.repository.port;
import com.hemovia.api.expedicao.dto.internal.TransportQuery;
import com.hemovia.api.identidade.model.AuthenticatedUser;
import com.hemovia.api.expedicao.model.entity.Transport;
import org.springframework.data.domain.Page;
public interface TransportQueryStore {
    Page<Transport> find(TransportQuery filter, AuthenticatedUser user, int page, int size);
}
