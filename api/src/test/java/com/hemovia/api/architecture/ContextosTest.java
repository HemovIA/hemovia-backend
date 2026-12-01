package com.hemovia.api.architecture;

import com.hemovia.api.estoque.model.contrato.ReservaDeBolsas;
import com.hemovia.api.requisicoes.service.usecase.AllocateBloodRequest;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

/*
Fronteiras da Parte 3: um pacote por bounded context, com as camadas dentro dele, domínio puro e
nenhum contexto usando o repositório de outro. A comunicação passa pelos contratos em model.contrato
ou por evento.
*/
class ContextosTest {

    static final String RAIZ = "com.hemovia.api";
    static final List<String> CONTEXTOS = List.of("estoque", "requisicoes", "expedicao", "identidade", "rede", "doacao", "estatisticas");
    static final List<String> CAMADAS = List.of("controller", "dto", "service", "model", "repository");

    static final JavaClasses PRODUCAO = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(RAIZ);

    @Test
    @DisplayName("@spec:AC-165 toda classe fica em contexto e camada, ou na raiz da aplicação")
    void ac165_classesEmContextoECamada() {
        var pacotes = Stream.concat(Stream.of(RAIZ), Stream.concat(CONTEXTOS.stream(), Stream.of("compartilhado"))
                .flatMap(contexto -> CAMADAS.stream().map(camada -> RAIZ + "." + contexto + "." + camada + "..")))
                .toArray(String[]::new);
        classes().that().resideInAPackage(RAIZ + "..").should().resideInAnyPackage(pacotes).check(PRODUCAO);
    }

    @Test
    @DisplayName("@spec:AC-165 cada bounded context tem apresentação, negócio e dados")
    void ac165_cadaContextoTemTresCamadas() {
        for (String contexto : CONTEXTOS) {
            for (String camada : List.of("controller", "service", "repository")) {
                var prefixo = RAIZ + "." + contexto + "." + camada;
                assertThat(PRODUCAO.stream().anyMatch(c -> c.getPackageName().startsWith(prefixo)))
                        .as("%s precisa da camada %s", contexto, camada).isTrue();
            }
        }
    }

    @Test
    @DisplayName("@spec:AC-165 o modelo de domínio não importa controller, repositório, JPA nem framework web")
    void ac165_dominioPuro() {
        noClasses().that().resideInAPackage("..model.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..controller..", "..repository..", "..dto..", "..service..", "..model.entity..",
                        "jakarta.persistence..", "jakarta.servlet..", "org.springframework..")
                .check(PRODUCAO);
    }

    @Test
    @DisplayName("@spec:AC-166 nenhum contexto usa o repositório de outro contexto")
    void ac166_semRepositorioDeOutroContexto() {
        for (String contexto : CONTEXTOS) {
            var alheios = CONTEXTOS.stream().filter(outro -> !outro.equals(contexto))
                    .map(outro -> RAIZ + "." + outro + ".repository..").toArray(String[]::new);
            noClasses().that().resideInAPackage(RAIZ + "." + contexto + "..")
                    .should().dependOnClassesThat().resideInAnyPackage(alheios)
                    .because("a comunicação entre contextos passa por model.contrato ou por evento")
                    .check(PRODUCAO);
        }
    }

    @Test
    @DisplayName("@spec:AC-166 Requisições aloca pela interface pública ReservaDeBolsas do Estoque")
    void ac166_requisicoesUsaReservaDeBolsas() {
        var dependencias = PRODUCAO.get(AllocateBloodRequest.class).getDirectDependenciesFromSelf().stream()
                .map(d -> d.getTargetClass().getName()).toList();
        assertThat(dependencias).contains(ReservaDeBolsas.class.getName());
        assertThat(dependencias).noneMatch(nome -> nome.startsWith(RAIZ + ".estoque.repository"));
        assertThat(Arrays.stream(ReservaDeBolsas.class.getMethods()).map(m -> m.getName())).contains("reservar");
    }
}
