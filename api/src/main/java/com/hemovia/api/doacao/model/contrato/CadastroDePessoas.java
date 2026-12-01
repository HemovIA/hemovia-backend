package com.hemovia.api.doacao.model.contrato;

import com.hemovia.api.doacao.model.entity.Person;

import java.util.Optional;
import java.util.UUID;

// Contrato publicado pelo contexto Doação para localizar a pessoa doadora
public interface CadastroDePessoas {

    Optional<Person> pessoa(UUID id);

    Optional<Person> pessoaPorCpf(String cpf);
}
