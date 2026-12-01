package com.hemovia.api.rede.repository.port;
import com.hemovia.api.identidade.model.AuthenticatedUser;
import com.hemovia.api.rede.model.entity.Hospital;
import org.springframework.data.domain.Page;
import java.util.UUID;
public interface HospitalQueryStore {
    Page<Hospital> find(UUID id, String name, String city, AuthenticatedUser user, int page, int size);
}
