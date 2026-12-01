package com.hemovia.api.identidade.service.usecase;

import com.hemovia.api.identidade.dto.response.UserResponse;
import com.hemovia.api.identidade.repository.port.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
Lista todos os usuários.
*/
@Service
@Transactional(readOnly = true)
public class ListUsers {

    private final UserRepository users;

    public ListUsers(UserRepository users) {
        this.users = users;
    }

    public List<UserResponse> execute() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }
}
