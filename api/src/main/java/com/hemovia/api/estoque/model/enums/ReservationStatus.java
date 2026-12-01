package com.hemovia.api.estoque.model.enums;

/** State of a bag reservation retained in the allocation history. */
public enum ReservationStatus {
    RESERVED,
    IN_TRANSIT,
    DELIVERED,
    RELEASED
}
