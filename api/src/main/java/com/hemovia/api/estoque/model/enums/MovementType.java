package com.hemovia.api.estoque.model.enums;

/** Reason category for an immutable blood bag stock history entry. */
public enum MovementType {
    ENTRY,
    RESERVATION,
    RELEASE,
    DISPATCH,
    DELIVERY,
    DISCARD
}
