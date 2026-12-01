package com.hemovia.api.requisicoes.model.enums;

/** Lifecycle state of a hospital blood request. */
public enum RequestStatus {
    PENDING,
    ALLOCATED,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED
}
