package com.hemovia.api.bdd;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/*
Runner do Cucumber (BDD) da Parte 3. O nome termina em Test para o Surefire e a CI executarem o cenário
Gherkin da Parte 2 a cada push, junto com os testes unitários.
Cenários executados (alocacao.feature): @spec:AC-163 estoque insuficiente e @spec:AC-164 reserva por FEFO.
*/
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.hemovia.api.bdd")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty")
class AlocacaoCucumberTest {
}
