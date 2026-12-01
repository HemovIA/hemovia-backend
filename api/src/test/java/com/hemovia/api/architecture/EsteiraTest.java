package com.hemovia.api.architecture;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/*
Esteira e README da Parte 3. O Maven roda dentro de api/, por isso os arquivos ficam um nível acima.
*/
class EsteiraTest {

    private static String ler(String caminho) throws IOException {
        return Files.readString(Path.of("..").resolve(caminho));
    }

    // Recorta o bloco de um job do workflow, do nome até o próximo job
    private static String job(String workflow, String nome) {
        int inicio = workflow.indexOf("\n  " + nome + ":");
        assertThat(inicio).as("job %s", nome).isPositive();
        int fim = workflow.indexOf("\n  # ", inicio + 1);
        return workflow.substring(inicio, fim < 0 ? workflow.length() : fim);
    }

    @Test
    @DisplayName("@spec:AC-168 push na main faz deploy só depois dos testes e da imagem")
    void ac168_deployDepoisDosTestes() throws IOException {
        var ci = ler(".github/workflows/ci-cd.yml");
        assertThat(job(ci, "image")).contains("needs: test");
        var deploy = job(ci, "deploy");
        assertThat(deploy).contains("needs: image", "github.ref == 'refs/heads/main'",
                "uses: ./.github/workflows/deploy-aws-demo.yml", "id-token: write", "operation: deploy", "ci_validated: true");
        assertThat(job(ci, "test")).contains("mvnw -B -Pbase-entities-acceptance verify");
        var reutilizado = ler(".github/workflows/deploy-aws-demo.yml");
        assertThat(reutilizado).contains("workflow_call:", "ci_validated:");
    }

    @Test
    @DisplayName("@spec:AC-168 teste de fumaça confere a API e a SPA publicadas")
    void ac168_testeDeFumaca() throws IOException {
        var smoke = job(ler(".github/workflows/ci-cd.yml"), "smoke");
        assertThat(smoke).contains("needs: deploy", "/api/v1/requests", "401", "test \"$spa\" = 200");
    }

    @Test
    @DisplayName("@spec:AC-169 README traz Arquitetura e Uso de IA")
    void ac169_readme() throws IOException {
        var readme = ler("README.md");
        assertThat(readme).contains("## Arquitetura", "## Uso de IA", "PO-CESAR-021", "docs/arquitetura/",
                "estoque/model/domain", "AlocacaoCucumberTest", "https://18.216.26.95/");
        for (String contexto : ContextosTest.CONTEXTOS) assertThat(readme).contains("`" + contexto + "`");
    }
}
