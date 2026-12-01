package com.hemovia.api.bdd;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

// Os passos do Cucumber usam o mesmo contexto Spring dos testes de aceite, com o PostgreSQL de teste
@CucumberContextConfiguration
@SpringBootTest
public class CucumberSpringConfiguration {
}
