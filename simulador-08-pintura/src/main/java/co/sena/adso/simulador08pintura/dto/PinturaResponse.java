package co.sena.adso.simulador08pintura.dto;

import java.math.BigDecimal;

public record PinturaResponse(
        BigDecimal areaTotal,
        long galones
) {}