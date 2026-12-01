package com.hemovia.api.expedicao.repository.adapter;

import com.hemovia.api.expedicao.dto.internal.TripPlan;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

@Repository
public class TripStore {
    public record Trip(UUID id, UUID centerId, UUID vehicleId, UUID driverId, Instant startedAt,
                       Instant completedAt, TripPlan plan, String centerName,
                       double centerLatitude, double centerLongitude) { }

    public record StopStatus(int position, Instant deliveredAt) { }

    private static final String SELECT = """
            select t.*, c.name as center_name, c.latitude as center_latitude, c.longitude as center_longitude
            from trips t join blood_centers c on c.id = t.blood_center_id
            """;
    private final JdbcClient jdbc;
    private final ObjectMapper mapper;

    public TripStore(JdbcClient jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    public boolean vehicleInUse(UUID vehicleId) {
        return jdbc.sql("select exists(select 1 from trips where vehicle_id = :vehicle and completed_at is null)")
                .param("vehicle", vehicleId).query(Boolean.class).single();
    }

    public Optional<Trip> find(UUID id, boolean lock) {
        return jdbc.sql(SELECT + " where t.id = :id" + (lock ? " for update of t" : ""))
                .param("id", id).query(this::read).optional();
    }

    public List<Trip> list(UUID ownerId, boolean driver) {
        String filter = driver ? "t.driver_id" : "t.blood_center_id";
        return jdbc.sql(SELECT + " where " + filter + " = :owner order by (t.completed_at is null) desc, t.started_at desc limit 100")
                .param("owner", ownerId).query(this::read).list();
    }

    public UUID create(UUID centerId, UUID vehicleId, UUID driverId, Instant startedAt, TripPlan plan) {
        UUID tripId = UUID.randomUUID();
        jdbc.sql("""
                insert into trips (id, blood_center_id, vehicle_id, driver_id, started_at, plan_json)
                values (:id, :center, :vehicle, :driver, :started, :plan)
                """).param("id", tripId).param("center", centerId).param("vehicle", vehicleId)
                .param("driver", driverId).param("started", utc(startedAt))
                .param("plan", mapper.writeValueAsString(plan)).update();
        for (int i = 0; i < plan.stops().size(); i++) {
            var stop = plan.stops().get(i);
            int position = i + 1;
            jdbc.sql("""
                    insert into trip_stops (trip_id, position, hospital_id) values (:trip, :position, :hospital)
                    """).param("trip", tripId).param("position", position).param("hospital", stop.hospitalId()).update();
            for (var item : stop.cargo()) {
                jdbc.sql("""
                        insert into trip_allocations (allocation_id, trip_id, stop_position) values (:allocation, :trip, :position)
                        """).param("allocation", item.allocationId()).param("trip", tripId).param("position", position).update();
            }
        }
        return tripId;
    }

    public List<StopStatus> statuses(UUID id) {
        return jdbc.sql("select position, delivered_at from trip_stops where trip_id = :id order by position")
                .param("id", id).query((row, n) -> new StopStatus(row.getInt("position"), instant(row, "delivered_at"))).list();
    }

    public void completeStop(UUID id, int position, UUID driverId, Instant at) {
        jdbc.sql("""
                update trip_stops set delivered_at = :at, delivered_by = :driver
                where trip_id = :id and position = :position
                """).param("id", id).param("position", position).param("driver", driverId).param("at", utc(at)).update();
    }

    public void completeTrip(UUID id, Instant at) {
        jdbc.sql("update trips set completed_at = :at where id = :id")
                .param("id", id).param("at", utc(at)).update();
    }

    private Trip read(ResultSet row, int index) throws SQLException {
        return new Trip(row.getObject("id", UUID.class), row.getObject("blood_center_id", UUID.class),
                row.getObject("vehicle_id", UUID.class), row.getObject("driver_id", UUID.class),
                instant(row, "started_at"), instant(row, "completed_at"),
                mapper.readValue(row.getString("plan_json"), TripPlan.class), row.getString("center_name"),
                row.getDouble("center_latitude"), row.getDouble("center_longitude"));
    }

    private static OffsetDateTime utc(Instant at) {
        return at.atOffset(ZoneOffset.UTC);
    }

    private static Instant instant(ResultSet row, String column) throws SQLException {
        var value = row.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }
}
