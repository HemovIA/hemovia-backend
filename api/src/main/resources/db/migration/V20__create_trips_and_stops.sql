ALTER TABLE hospital ADD COLUMN delivery_address VARCHAR(255);

CREATE TABLE trips (
    id UUID PRIMARY KEY,
    blood_center_id UUID NOT NULL REFERENCES blood_centers(id),
    vehicle_id UUID NOT NULL REFERENCES vehicles(id),
    driver_id UUID NOT NULL REFERENCES users(id),
    started_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,
    plan_json TEXT NOT NULL
);

CREATE UNIQUE INDEX uk_trips_active_vehicle ON trips(vehicle_id) WHERE completed_at IS NULL;
CREATE INDEX ix_trips_driver_started ON trips(driver_id, started_at DESC);
CREATE INDEX ix_trips_center_started ON trips(blood_center_id, started_at DESC);

CREATE TABLE trip_stops (
    trip_id UUID NOT NULL REFERENCES trips(id),
    position INTEGER NOT NULL CHECK (position > 0),
    hospital_id UUID NOT NULL REFERENCES hospital(id),
    delivered_at TIMESTAMPTZ,
    delivered_by UUID REFERENCES users(id),
    PRIMARY KEY (trip_id, position),
    UNIQUE (trip_id, hospital_id)
);

CREATE TABLE trip_allocations (
    allocation_id UUID PRIMARY KEY REFERENCES allocations(id),
    trip_id UUID NOT NULL,
    stop_position INTEGER NOT NULL,
    FOREIGN KEY (trip_id, stop_position) REFERENCES trip_stops(trip_id, position)
);
