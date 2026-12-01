package com.hemovia.api.estatisticas.dto.internal;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.enums.BloodType;
import com.hemovia.api.compartilhado.model.enums.RhFactor;

public record InventoryCount(BloodType bloodType, RhFactor rhFactor, BloodComponent component, long count) { }
