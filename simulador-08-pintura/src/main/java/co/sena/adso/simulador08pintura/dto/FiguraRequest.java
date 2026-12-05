package co.sena.adso.simulador08pintura.dto;

import java.math.BigDecimal;

public record FiguraRequest(
        String figura,
        BigDecimal base,
        BigDecimal altura
) {}