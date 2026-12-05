package co.sena.adso.simulador08pintura.dto;

import java.math.BigDecimal;
import java.util.List;

public record PinturaRequest(
        List<FiguraRequest> paredes,
        BigDecimal rendimientoM2PorGalon
) {}
