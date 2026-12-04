package com.hemovia.api.bdd;

import com.hemovia.api.compartilhado.model.valueobject.Cpf;
import com.hemovia.api.compartilhado.model.valueobject.Email;
import com.hemovia.api.compartilhado.service.port.output.ClockProvider;
import com.hemovia.api.identidade.controller.security.SessionCookies;
import com.hemovia.api.identidade.model.User;
import com.hemovia.api.identidade.model.enums.Role;
import com.hemovia.api.identidade.service.port.output.AccessTokenIssuer;
import com.hemovia.api.support.RouteGraphFixtures;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/*
Passos do cenário Gherkin da alocação. Eles falam com a API por HTTP (MockMvc) e conferem o PostgreSQL,
como os testes de aceite da POOUS06, sem chamar classes internas.
*/
public class AlocacaoSteps {

    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenIssuer issuer;
    @Autowired ClockProvider clock;
    @Autowired ObjectMapper json;

    private MockMvc mvc;
    private UUID hospital;
    private UUID hemocentro;
    private UUID noHemocentro;
    private UUID noHospital;
    private UUID requisicao;
    private UUID bolsaIncompativel;
    private Cookie sessao;
    private MvcResult resposta;
    private final List<UUID> bolsas = new ArrayList<>();
    private final Map<Integer, UUID> bolsaPorDias = new LinkedHashMap<>();

    @Before
    public void prepararRede() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        hospital = UUID.randomUUID();
        hemocentro = UUID.randomUUID();
        jdbc.update("insert into hospital(id,name,city,latitude,longitude,priority) values (?, 'Hospital BDD', 'Recife', 0, 0, 1)", hospital);
        jdbc.update("insert into blood_centers(id,name,city,latitude,longitude) values (?, 'Hemocentro BDD', 'Recife', 0, 0)", hemocentro);
        noHemocentro = RouteGraphFixtures.center(jdbc, hemocentro);
        noHospital = RouteGraphFixtures.hospital(jdbc, hospital);
        RouteGraphFixtures.edge(jdbc, noHemocentro, noHospital, 60);
    }

    @After
    public void limpar() {
        if (requisicao != null) {
            List<UUID> rotas = jdbc.queryForList("select route_id from allocations where request_id=? and route_id is not null", UUID.class, requisicao);
            jdbc.update("delete from allocation_items where allocation_id in (select id from allocations where request_id = ?)", requisicao);
            jdbc.update("delete from route_waypoints where route_id in (select route_id from allocations where request_id=?)", requisicao);
            jdbc.update("delete from delivery_route_nodes where route_id in (select route_id from allocations where request_id=?)", requisicao);
            jdbc.update("delete from allocations where request_id = ?", requisicao);
            for (UUID rota : rotas) jdbc.update("delete from delivery_routes where id=?", rota);
            jdbc.update("delete from blood_requests where id = ?", requisicao);
        }
        for (UUID bolsa : bolsas) jdbc.update("delete from blood_bags where id = ?", bolsa);
        RouteGraphFixtures.cleanup(jdbc, noHemocentro, noHospital);
        jdbc.update("delete from blood_centers where id = ?", hemocentro);
        jdbc.update("delete from hospital where id = ?", hospital);
    }

    @Dado("que uma operadora do hemocentro está autenticada")
    public void operadoraAutenticada() {
        User operadora = User.restore(UUID.randomUUID(), "Operadora BDD", new Email("operadora@example.com"),
                new Cpf("52998224725"), null, "hash", Role.HEMOCENTRO, true, null, hemocentro, null);
        sessao = new Cookie(SessionCookies.ACCESS, issuer.issue(operadora).value());
    }

    @E("há uma requisição pendente de {int} bolsas de hemácias {word} {word}")
    public void requisicaoPendente(int quantidade, String grupo, String fator) {
        requisicao = UUID.randomUUID();
        jdbc.update("insert into blood_requests(id,hospital_id,blood_type,rh_factor,component,quantity,status,created_at,updated_at,priority) "
                        + "values (?,?,?,?,'RED_BLOOD_CELLS',?,'PENDING',now(),now(),'HIGH')",
                requisicao, hospital, grupo, fatorRh(fator), quantidade);
    }

    @E("o hemocentro tem apenas {int} bolsas elegíveis para essa requisição")
    public void bolsasElegiveisAbNegativo(int quantidade) {
        for (int i = 0; i < quantidade; i++) bolsa("AB", "NEGATIVE", 5 + i);
    }

    @E("o hemocentro tem bolsas elegíveis que vencem em {int}, {int} e {int} dias")
    public void bolsasComValidades(int primeira, int segunda, int terceira) {
        for (int dias : List.of(terceira, primeira, segunda)) bolsaPorDias.put(dias, bolsa("A", "POSITIVE", dias));
    }

    @E("há uma bolsa B positivo com validade em 1 dia, incompatível com a requisição")
    public void bolsaIncompativel() {
        bolsaIncompativel = bolsa("B", "POSITIVE", 1);
    }

    @Quando("a operadora solicita a alocação com CSRF válido")
    public void solicitaAlocacao() throws Exception {
        Cookie csrf = mvc.perform(get("/api/v1/auth/csrf")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        resposta = mvc.perform(post("/api/v1/requests/{id}/allocate", requisicao)
                .cookie(sessao, csrf).header("X-XSRF-TOKEN", csrf.getValue())).andReturn();
    }

    @Então("a API responde {int} com o código {string}")
    public void respondeComCodigo(int status, String codigo) throws Exception {
        assertThat(resposta.getResponse().getStatus()).isEqualTo(status);
        assertThat(json.readTree(resposta.getResponse().getContentAsString()).get("error").asText()).isEqualTo(codigo);
    }

    @Então("a API responde {int}")
    public void responde(int status) {
        assertThat(resposta.getResponse().getStatus()).isEqualTo(status);
    }

    @Então("a resposta contém a rota calculada para o hospital")
    public void respostaComRota() throws Exception {
        var body = json.readTree(resposta.getResponse().getContentAsString());
        assertThat(body.get("route")).isNotNull();
        assertThat(body.get("route").get("nodeIds").isArray()).isTrue();
        assertThat(body.get("route").get("estimatedDurationSeconds").asLong()).isPositive();
    }

    @E("a requisição continua em {string}")
    public void requisicaoContinuaEm(String estado) {
        assertThat(estadoDaRequisicao()).isEqualTo(estado);
    }

    @E("a requisição fica em {string}")
    public void requisicaoFicaEm(String estado) {
        assertThat(estadoDaRequisicao()).isEqualTo(estado);
    }

    @E("as {int} bolsas continuam em {string}")
    public void bolsasContinuamEm(int quantidade, String estado) {
        assertThat(bolsas).hasSize(quantidade);
        for (UUID bolsa : bolsas) assertThat(estadoDaBolsa(bolsa)).isEqualTo(estado);
    }

    @E("as bolsas que vencem em {int} e {int} dias ficam em {string}")
    public void bolsasFicamEm(int primeira, int segunda, String estado) {
        assertThat(estadoDaBolsa(bolsaPorDias.get(primeira))).isEqualTo(estado);
        assertThat(estadoDaBolsa(bolsaPorDias.get(segunda))).isEqualTo(estado);
    }

    @E("a bolsa que vence em {int} dias continua em {string}")
    public void bolsaContinuaEm(int dias, String estado) {
        assertThat(estadoDaBolsa(bolsaPorDias.get(dias))).isEqualTo(estado);
    }

    @E("a bolsa incompatível continua em {string}")
    public void bolsaIncompativelContinuaEm(String estado) {
        assertThat(estadoDaBolsa(bolsaIncompativel)).isEqualTo(estado);
    }

    @E("nenhuma alocação ou reserva é gravada para a requisição")
    public void nenhumaAlocacao() {
        assertThat(jdbc.queryForObject("select count(*) from allocations where request_id=?", Long.class, requisicao)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from allocation_items where allocation_id in "
                + "(select id from allocations where request_id=?)", Long.class, requisicao)).isZero();
    }

    private UUID bolsa(String grupo, String fator, int diasParaVencer) {
        UUID id = UUID.randomUUID();
        bolsas.add(id);
        LocalDate hoje = clock.now().atZone(ZoneOffset.UTC).toLocalDate();
        jdbc.update("insert into blood_bags(id,blood_center_id,blood_type_enum,rh_factor,component,collection_date,expiration_date,status) "
                        + "values (?,?,?,?,'RED_BLOOD_CELLS',?,?,'AVAILABLE')",
                id, hemocentro, grupo, fator, hoje.minusDays(10), hoje.plusDays(diasParaVencer));
        return id;
    }

    private static String fatorRh(String fator) {
        return fator.startsWith("neg") ? "NEGATIVE" : "POSITIVE";
    }

    private String estadoDaRequisicao() {
        return jdbc.queryForObject("select status from blood_requests where id=?", String.class, requisicao);
    }

    private String estadoDaBolsa(UUID id) {
        return jdbc.queryForObject("select status from blood_bags where id=?", String.class, id);
    }
}
