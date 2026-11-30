package co.sena.adso.servicio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SolicitudConversionDTO(
        @NotNull(message = "El campo 'valor' es obligatorio.")
        BigDecimal valor,

        @NotBlank(message = "El campo 'de' es obligatorio.")
        String de,

        @NotBlank(message = "El campo 'a' es obligatorio.")
        String a
) {}