package co.sena.adso.servicio.service;

import co.sena.adso.servicio.dto.RespuestaConversionDTO;
import co.sena.adso.servicio.dto.SolicitudConversionDTO;
import co.sena.adso.servicio.exception.TemperaturaException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class TemperaturaService {

    private static final Set<String> ESCALAS_VALIDAS = Set.of("C", "F", "K");
    private static final BigDecimal CERO_ABSOLUTO_C = new BigDecimal("-273.15");
    private static final BigDecimal OFFSET_KELVIN = new BigDecimal("273.15");
    private static final BigDecimal NUEVE = new BigDecimal("9");
    private static final BigDecimal CINCO = new BigDecimal("5");
    private static final BigDecimal TREINTA_Y_DOS = new BigDecimal("32");

    public RespuestaConversionDTO convertir(SolicitudConversionDTO solicitud) {
        validarEscala(solicitud.de());
        validarEscala(solicitud.a());

        BigDecimal valorEntrada = solicitud.valor();
        BigDecimal celsius = aCelsius(valorEntrada, solicitud.de());

        if (celsius.compareTo(CERO_ABSOLUTO_C) < 0) {
            throw new TemperaturaException(
                    "BAJO_CERO_ABSOLUTO",
                    "La temperatura está por debajo del cero absoluto (-273.15°C)."
            );
        }

        BigDecimal convertido = desdeCelsius(celsius, solicitud.a());
        BigDecimal redondeado = convertido.setScale(2, RoundingMode.HALF_UP);

        return new RespuestaConversionDTO(redondeado);
    }

    private void validarEscala(String escala) {
        if (escala == null || !ESCALAS_VALIDAS.contains(escala)) {
            throw new TemperaturaException(
                    "ESCALA_DESCONOCIDA",
                    "La escala debe ser exactamente 'C', 'F' o 'K'."
            );
        }
    }

    private BigDecimal aCelsius(BigDecimal valor, String escala) {
        return switch (escala) {
            case "C" -> valor;
            case "F" -> valor.subtract(TREINTA_Y_DOS)
                    .multiply(CINCO, MathContext.DECIMAL128)
                    .divide(NUEVE, 10, RoundingMode.HALF_UP);
            case "K" -> valor.subtract(OFFSET_KELVIN);
            default -> throw new TemperaturaException(
                    "ESCALA_DESCONOCIDA",
                    "La escala debe ser exactamente 'C', 'F' o 'K'."
            );
        };
    }

    private BigDecimal desdeCelsius(BigDecimal celsius, String escalaDestino) {
        return switch (escalaDestino) {
            case "C" -> celsius;
            case "F" -> celsius.multiply(NUEVE, MathContext.DECIMAL128)
                    .divide(CINCO, 10, RoundingMode.HALF_UP)
                    .add(TREINTA_Y_DOS);
            case "K" -> celsius.add(OFFSET_KELVIN);
            default -> throw new TemperaturaException(
                    "ESCALA_DESCONOCIDA",
                    "La escala debe ser exactamente 'C', 'F' o 'K'."
            );
        };
    }
}