package com.hemovia.api.doacao.repository.adapter;

import com.hemovia.api.doacao.model.contrato.CadastroDePessoas;
import com.hemovia.api.doacao.model.entity.Person;
import com.hemovia.api.doacao.repository.jpa.PersonRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

// Implementa o contrato da Doação com a tabela de pessoas do próprio contexto
@Repository
public class CadastroDePessoasAdapter implements CadastroDePessoas {
    private final PersonRepository people;

    public CadastroDePessoasAdapter(PersonRepository people) {
        this.people = people;
    }

    @Override
    public Optional<Person> pessoa(UUID id) {
        return people.findById(id);
    }

    @Override
    public Optional<Person> pessoaPorCpf(String cpf) {
        return people.findByCpf(cpf);
    }
}
