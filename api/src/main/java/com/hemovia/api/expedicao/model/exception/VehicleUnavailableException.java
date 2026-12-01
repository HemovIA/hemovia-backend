package com.hemovia.api.expedicao.model.exception;


import com.hemovia.api.compartilhado.model.exception.DomainException;
public final class VehicleUnavailableException extends DomainException {
    public VehicleUnavailableException() { super("O veículo já está em transporte."); }
    @Override public String code() { return "VEHICLE_UNAVAILABLE"; }
}
