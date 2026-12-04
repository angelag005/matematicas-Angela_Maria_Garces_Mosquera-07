package co.sena.adso.servicio08geometria.controller;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/geometria/area")
public class GeometriaMockController {

    // Ajusta aquí el nombre del campo ("area") y el valor BigDecimal según el contrato del proveedor.
    private static final BigDecimal AREA_EJEMPLO = new BigDecimal("10.00");

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<RespuestaAreaMock> calcularArea(@RequestBody Map<String, Object> cuerpoSolicitud) {
        // Si el contrato requiere otro nombre de campo o más propiedades, ajusta RespuestaAreaMock.
        return ResponseEntity.ok(new RespuestaAreaMock(AREA_EJEMPLO));
    }

    public record RespuestaAreaMock(BigDecimal area) {
    }
}