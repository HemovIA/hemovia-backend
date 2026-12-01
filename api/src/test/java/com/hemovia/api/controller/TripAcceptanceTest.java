package com.hemovia.api.controller;

import com.hemovia.api.identidade.controller.security.SessionCookies;
import com.hemovia.api.expedicao.dto.request.StartTripRequest;
import com.hemovia.api.expedicao.dto.request.TripPlanRequest;
import com.hemovia.api.expedicao.model.RoadSegment;
import com.hemovia.api.identidade.model.User;
import com.hemovia.api.identidade.model.enums.Role;
import com.hemovia.api.expedicao.model.exception.InvalidRouteException;
import com.hemovia.api.expedicao.model.exception.RoutingProviderUnavailableException;
import com.hemovia.api.compartilhado.model.valueobject.Cpf;
import com.hemovia.api.compartilhado.model.valueobject.Email;
import com.hemovia.api.compartilhado.model.valueobject.GeoPoint;
import com.hemovia.api.identidade.service.port.output.AccessTokenIssuer;
import com.hemovia.api.compartilhado.service.port.output.ClockProvider;
import com.hemovia.api.expedicao.service.port.output.RoadRoutingProvider;
import jakarta.servlet.http.Cookie;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("integration")
@SpringBootTest
@Import(TripAcceptanceTest.RoutingTestConfiguration.class)

class TripAcceptanceTest {
    private static final String API = "/api/v1";
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired ClockProvider clock;
    @Autowired AccessTokenIssuer issuer;
    @Autowired ObjectMapper json;
    @Autowired FixtureRoads roads;
    MockMvc mvc;
    UUID center, vehicle, driver, hospitalA, hospitalB;
    Cookie dispatch, driverAccess;
    Instant departure;

    record Batch(UUID request, UUID bag, UUID allocation) { }

    @BeforeEach
    void prepare() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        departure = clock.now().minusSeconds(15);
        center = UUID.randomUUID();
        hospitalA = hospital("Hospital A", 1);
        hospitalB = hospital("Hospital B", 2);
        vehicle = UUID.randomUUID();
        driver = UUID.randomUUID();
        jdbc.update("insert into blood_centers(id,name,city,latitude,longitude) values (?,'Hemocentro','Recife',0,0)", center);
        jdbc.update("insert into vehicles(id,code,capacity) values (?,?,20)", vehicle, vehicle.toString());
        jdbc.update("""
                insert into users(id,name,email,cpf,password,role,active,vehicle_id)
                values (?, 'Motorista', ?, ?, 'hash', 'TRANSPORTADOR', true, ?)
                """, driver, driver + "@example.org", String.format("%011d", Math.floorMod(driver.getLeastSignificantBits(), 100000000000L)), vehicle);
        dispatch = access(UUID.randomUUID(), Role.HEMOCENTRO, null, center, null);
        driverAccess = access(driver, Role.TRANSPORTADOR, null, null, vehicle);
        roads.failures.clear();
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class RoutingTestConfiguration {
        @Bean @Primary FixtureRoads fixtureRoads() { return new FixtureRoads(); }
    }

    static class FixtureRoads implements RoadRoutingProvider {
        final java.util.Queue<RuntimeException> failures = new java.util.concurrent.ConcurrentLinkedQueue<>();

        @Override public RoadSegment route(GeoPoint from, GeoPoint to) {
            var failure = failures.poll();
            if (failure != null) throw failure;
            return road(List.of(from, to));
        }

        @Override public RoadSegment route(List<GeoPoint> points) {
            return road(points);
        }

        @Override public long[][] travelTimes(List<GeoPoint> points) {
            long[][] matrix = new long[points.size()][points.size()];
            for (int i = 0; i < points.size(); i++) {
                for (int j = 0; j < points.size(); j++) {
                    matrix[i][j] = (long) Math.abs(points.get(i).longitude() - points.get(j).longitude()) * 60;
                }
            }
            return matrix;
        }
    }

    @Test @DisplayName("@spec:AC-140 calcula e persiste a rota usando somente as coordenadas dos cadastros")
    void calculatesWithoutGraph() throws Exception {
        send("/routes/calculate", new com.hemovia.api.expedicao.dto.request.CalculateRouteRequest(hospitalA,
                com.hemovia.api.compartilhado.model.enums.BloodComponent.RED_BLOOD_CELLS, departure.plusSeconds(3600)), dispatch)
                .andExpect(status().isOk()).andExpect(jsonPath("$.estimatedDurationSeconds").value(60))
                .andExpect(jsonPath("$.geometry.coordinates[1][0]").value(1));
        Batch batch = batch(hospitalA, "MEDIUM", 3600, true);
        assertThat(jdbc.queryForObject("select route_id from allocations where id=?", UUID.class, batch.allocation)).isNotNull();
    }

    @Test @DisplayName("@spec:AC-142 falha temporária e trecho sem rota preservam o estoque e admitem nova tentativa")
    void routingFailureRollsBack() throws Exception {
        Batch batch = batch(hospitalA, "MEDIUM", 3600, false);
        roads.failures.add(new RoutingProviderUnavailableException("Serviço de roteamento indisponível."));
        roads.failures.add(new InvalidRouteException("Não há rota viária entre os pontos."));
        send("/requests/" + batch.request + "/allocate", null, dispatch).andExpect(status().isServiceUnavailable());
        assertThat(state("blood_bags", batch.bag)).isEqualTo("AVAILABLE");
        send("/requests/" + batch.request + "/allocate", null, dispatch).andExpect(status().isUnprocessableEntity());
        assertThat(state("blood_requests", batch.request)).isEqualTo("PENDING");
        send("/requests/" + batch.request + "/allocate", null, dispatch).andExpect(status().isCreated());
        assertThat(state("blood_bags", batch.bag)).isEqualTo("RESERVED");
    }

    @Test @DisplayName("@spec:AC-143 @spec:AC-144 @spec:AC-145 somente alocações elegíveis e carga exatamente selecionada")
    void selectsEligibleCargo() throws Exception {
        var first = batch(hospitalA, "HIGH", 3600, true);
        var second = batch(hospitalA, "MEDIUM", 3600, true);
        var third = batch(hospitalB, "LOW", 3600, true);
        var omitted = batch(hospitalB, "LOW", 3600, true);
        var pending = batch(hospitalB, "LOW", 3600, false);
        mvc.perform(get(API + "/trips/planning/candidates").cookie(dispatch)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[?(@.requestId == '" + pending.request + "')]").isEmpty());
        var input = input(false, first, second, third);
        send("/trips/planning/preview", input, dispatch).andExpect(status().isOk())
                .andExpect(jsonPath("$.stops.length()").value(2))
                .andExpect(jsonPath("$.stops[0].cargo.length()").value(2))
                .andExpect(jsonPath("$.stops[1].cargo[0].bagIds[0]").value(third.bag.toString()))
                .andExpect(jsonPath("$.stops[1].cargo[0].requestId").value(third.request.toString()));
        assertThat(state("blood_bags", omitted.bag)).isEqualTo("RESERVED");
        jdbc.update("update blood_requests set status='CANCELLED' where id=?", third.request);
        send("/trips/planning/preview", input, dispatch).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString(third.allocation.toString())));
        assertThat(state("blood_bags", first.bag)).isEqualTo("RESERVED");
    }

    @Test @DisplayName("@spec:AC-146 @spec:AC-147 @spec:AC-148 @spec:AC-149 prazos, prioridades e volta alteram o roteiro")
    void ordersWithDeadlinesAndReturn() throws Exception {
        var first = batch(hospitalA, "CRITICAL", 3600, true);
        var second = batch(hospitalB, "LOW", 190, true);
        send("/trips/planning/preview", input(false, first, second), dispatch).andExpect(status().isOk())
                .andExpect(jsonPath("$.feasible").value(true))
                .andExpect(jsonPath("$.stops[0].hospitalId").value(hospitalB.toString()))
                .andExpect(jsonPath("$.stops[0].delivery").isNotEmpty())
                .andExpect(jsonPath("$.durationSeconds").value(300))
                .andExpect(jsonPath("$.returnAt").isEmpty());
        jdbc.update("update blood_requests set delivery_deadline=? where id=?", Timestamp.from(departure.plusSeconds(3600)), second.request);
        send("/trips/planning/preview", input(true, first, second), dispatch).andExpect(status().isOk())
                .andExpect(jsonPath("$.stops[0].hospitalId").value(hospitalA.toString()))
                .andExpect(jsonPath("$.durationSeconds").value(360))
                .andExpect(jsonPath("$.returnAt").isNotEmpty());
        jdbc.update("update blood_requests set delivery_deadline=? where id=?", Timestamp.from(departure.plusSeconds(90)), second.request);
        send("/trips/planning/preview", input(false, first, second), dispatch).andExpect(status().isOk())
                .andExpect(jsonPath("$.feasible").value(false))
                .andExpect(jsonPath("$.conflicts[0].requestId").value(second.request.toString()));
    }

    @Test @DisplayName("@spec:AC-150 @spec:AC-153 @spec:AC-154 @spec:AC-155 @spec:AC-156 @spec:AC-157 viagem, parada, escopo e retorno")
    void dispatchesAndCompletesByStop() throws Exception {
        var a = batch(hospitalA, "CRITICAL", 3600, true);
        var b = batch(hospitalB, "LOW", 3600, true);
        UUID trip = start(input(true, a, b));
        assertThat(state("blood_bags", a.bag)).isEqualTo("IN_TRANSIT");
        assertThat(state("blood_requests", b.request)).isEqualTo("IN_TRANSIT");
        var other = access(UUID.randomUUID(), Role.TRANSPORTADOR, null, null, vehicle);
        mvc.perform(get(API + "/trips").cookie(other)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get(API + "/trips/" + trip).cookie(other)).andExpect(status().isNotFound());
        mvc.perform(get(API + "/trips").cookie(driverAccess)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].plan.stops[0].cargo[0].bagIds[0]").value(a.bag.toString()));
        var hospitalAccess = access(UUID.randomUUID(), Role.HOSPITAL, hospitalA, null, null);
        mvc.perform(get(API + "/requests/" + a.request).cookie(hospitalAccess)).andExpect(status().isOk())
                .andExpect(jsonPath("$.request.status").value("IN_TRANSIT"));
        mvc.perform(get(API + "/requests/" + b.request).cookie(hospitalAccess)).andExpect(status().isNotFound());
        String firstStop = "/trips/" + trip + "/stops/1/complete";
        send(firstStop, null, driverAccess).andExpect(status().isOk());
        Timestamp delivered = jdbc.queryForObject("select delivered_at from trip_stops where trip_id=? and position=1", Timestamp.class, trip);
        send(firstStop, null, driverAccess).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select delivered_at from trip_stops where trip_id=? and position=1", Timestamp.class, trip)).isEqualTo(delivered);
        assertThat(state("blood_bags", a.bag)).isEqualTo("DELIVERED");
        assertThat(state("blood_bags", b.bag)).isEqualTo("IN_TRANSIT");
        send("/trips/" + trip + "/stops/2/complete", null, driverAccess).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNING"));
        var c = batch(hospitalA, "LOW", 3600, true);
        var next = input(false, c);
        UUID nextVersion = version(next);
        send("/trips", new StartTripRequest(next, nextVersion), dispatch).andExpect(status().isConflict());
        assertThat(state("blood_bags", c.bag)).isEqualTo("RESERVED");
        send("/trips/" + trip + "/return", null, driverAccess).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
        UUID nextTrip = start(next);
        send("/trips/" + nextTrip + "/stops/1/complete", null, driverAccess).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @AfterEach
    void cleanup() {
        if (center == null) return;
        jdbc.update("delete from trip_allocations where trip_id in (select id from trips where blood_center_id=?)", center);
        jdbc.update("delete from trip_stops where trip_id in (select id from trips where blood_center_id=?)", center);
        jdbc.update("delete from trips where blood_center_id=?", center);
        jdbc.update("delete from transports where vehicle_id=?", vehicle);
        jdbc.update("delete from allocation_items where allocation_id in (select id from allocations where blood_center_id=?)", center);
        jdbc.update("delete from allocations where blood_center_id=?", center);
        jdbc.update("delete from route_waypoints where route_id in (select id from delivery_routes where origin_id=?)", center);
        jdbc.update("delete from delivery_route_nodes where route_id in (select id from delivery_routes where origin_id=?)", center);
        jdbc.update("delete from delivery_routes where origin_id=?", center);
        jdbc.update("delete from blood_requests where hospital_id in (?,?)", hospitalA, hospitalB);
        jdbc.update("delete from blood_bags where blood_center_id=?", center);
        jdbc.update("delete from users where id=?", driver);
        jdbc.update("delete from vehicles where id=?", vehicle);
        jdbc.update("delete from hospital where id in (?,?)", hospitalA, hospitalB);
        jdbc.update("delete from blood_centers where id=?", center);
    }

    @Test @DisplayName("@spec:AC-151 saídas concorrentes no mesmo veículo preservam a seleção rejeitada")
    void dispatchCompetition() throws Exception {
        var a = batch(hospitalA, "HIGH", 3600, true);
        var b = batch(hospitalB, "LOW", 3600, true);
        var first = input(false, a);
        var second = input(false, b);
        var options = List.of(new StartTripRequest(first, version(first)), new StartTripRequest(second, version(second)));
        try (var pool = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            var gate = new java.util.concurrent.CyclicBarrier(2);
            var resultA = pool.submit(() -> { gate.await(10, java.util.concurrent.TimeUnit.SECONDS);
                return send("/trips", options.get(0), dispatch).andReturn().getResponse().getStatus(); });
            var resultB = pool.submit(() -> { gate.await(10, java.util.concurrent.TimeUnit.SECONDS);
                return send("/trips", options.get(1), dispatch).andReturn().getResponse().getStatus(); });
            assertThat(List.of(resultA.get(20, java.util.concurrent.TimeUnit.SECONDS),
                    resultB.get(20, java.util.concurrent.TimeUnit.SECONDS))).containsExactlyInAnyOrder(201, 409);
        }
        assertThat(List.of(state("blood_bags", a.bag), state("blood_bags", b.bag)))
                .containsExactlyInAnyOrder("IN_TRANSIT", "RESERVED");
    }

    @Test @DisplayName("@spec:AC-152 o transporte de um destino mantém o contrato de histórico")
    void legacyHistory() throws Exception {
        var batch = batch(hospitalA, "MEDIUM", 3600, true);
        var request = new com.hemovia.api.expedicao.dto.request.StartTransportRequest(batch.allocation, vehicle);
        var legacy = send("/transports/start", request, dispatch).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        var id = json.readTree(legacy).path("id").asText();
        var hospitalAccess = access(UUID.randomUUID(), Role.HOSPITAL, hospitalA, null, null);
        mvc.perform(get(API + "/transports/" + id).cookie(hospitalAccess)).andExpect(status().isOk())
                .andExpect(jsonPath("$.transport.status").value("IN_TRANSIT"))
                .andExpect(jsonPath("$.route.estimatedDurationSeconds").value(60))
                .andExpect(jsonPath("$.bloodBagIds[0]").value(batch.bag.toString()));
    }

    private UUID hospital(String name, int longitude) {
        UUID id = UUID.randomUUID();
        jdbc.update("insert into hospital(id,name,city,latitude,longitude,priority) values (?,?,'Recife',0,?,1)", id, name, longitude);
        return id;
    }

    private Batch batch(UUID hospital, String priority, long deadlineSeconds, boolean allocate) throws Exception {
        UUID request = UUID.randomUUID(), bag = UUID.randomUUID();
        var today = clock.now().atZone(ZoneOffset.UTC).toLocalDate();
        jdbc.update("""
                insert into blood_requests(id,hospital_id,blood_type,rh_factor,component,quantity,status,created_at,updated_at,priority,delivery_deadline)
                values (?,?,'O','POSITIVE','RED_BLOOD_CELLS',1,'PENDING',now(),now(),?,?)
                """, request, hospital, priority, Timestamp.from(departure.plusSeconds(deadlineSeconds)));
        jdbc.update("""
                insert into blood_bags(id,blood_center_id,blood_type_enum,rh_factor,component,collection_date,expiration_date,status)
                values (?,?,'O','POSITIVE','RED_BLOOD_CELLS',?,?,'AVAILABLE')
                """, bag, center, today.minusDays(1), today.plusDays(5));
        UUID allocation = null;
        if (allocate) {
            send("/requests/" + request + "/allocate", null, dispatch).andExpect(status().isCreated());
            allocation = jdbc.queryForObject("select id from allocations where request_id=?", UUID.class, request);
            bag = jdbc.queryForObject("select blood_bag_id from allocation_items where allocation_id=?", UUID.class, allocation);
        }
        return new Batch(request, bag, allocation);
    }

    private TripPlanRequest input(boolean back, Batch... batches) {
        return new TripPlanRequest(java.util.Arrays.stream(batches).map(Batch::allocation).toList(), vehicle, driver, departure, 1, back);
    }

    private UUID version(TripPlanRequest input) throws Exception {
        var body = send("/trips/planning/preview", input, dispatch).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return UUID.fromString(json.readTree(body).path("version").asText());
    }

    private UUID start(TripPlanRequest input) throws Exception {
        var body = send("/trips", new StartTripRequest(input, version(input)), dispatch).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(json.readTree(body).path("id").asText());
    }

    private ResultActions send(String path, Object input, Cookie access) throws Exception {
        var csrf = mvc.perform(get(API + "/auth/csrf")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        var request = post(API + path).cookie(access, csrf).header("X-XSRF-TOKEN", csrf.getValue());
        if (input != null) request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(input));
        return mvc.perform(request);
    }

    private String state(String table, UUID id) {
        return jdbc.queryForObject("select status from " + table + " where id=?", String.class, id);
    }

    private Cookie access(UUID id, Role role, UUID hospital, UUID bloodCenter, UUID vehicleId) {
        var user = User.restore(id, "Conta de teste", new Email("teste@example.org"), new Cpf("52998224725"),
                null, "hash", role, true, hospital, bloodCenter, vehicleId);
        return new Cookie(SessionCookies.ACCESS, issuer.issue(user).value());
    }

    private static RoadSegment road(List<GeoPoint> points) {
        return new RoadSegment(BigDecimal.valueOf(points.size() - 1), 60, points);
    }
}
