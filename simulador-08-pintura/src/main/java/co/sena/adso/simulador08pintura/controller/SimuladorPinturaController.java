package co.sena.adso.simulador08pintura.controller;

import co.sena.adso.simulador08pintura.client.GeometriaClient;
import co.sena.adso.simulador08pintura.dto.ErrorResponse;
import co.sena.adso.simulador08pintura.dto.FiguraRequest;
import co.sena.adso.simulador08pintura.dto.PinturaRequest;
import co.sena.adso.simulador08pintura.dto.PinturaResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;

@RestController
@RequestMapping("/api/simulador/pintura")
public class SimuladorPinturaController {

    private final GeometriaClient geometriaClient;

    public SimuladorPinturaController(GeometriaClient geometriaClient) {
        this.geometriaClient = geometriaClient;
    }

    @PostMapping
    public ResponseEntity<PinturaResponse> simular(@RequestBody PinturaRequest request) {
        validarSolicitud(request);

        BigDecimal areaTotal = BigDecimal.ZERO;
        for (FiguraRequest pared : request.paredes()) {
            BigDecimal areaPared = geometriaClient.calcularArea(pared);
            areaTotal = areaTotal.add(areaPared);
        }

        long galones = areaTotal
                .divide(request.rendimientoM2PorGalon(), 0, RoundingMode.CEILING)
                .longValueExact();

        return ResponseEntity.ok(new PinturaResponse(areaTotal, galones));
    }

    private void validarSolicitud(PinturaRequest request) {
        if (request == null || request.paredes() == null) {
            throw new GeometriaClient.SolicitudInvalidaException("El campo 'paredes' es obligatorio.");
        }
        int cantidadParedes = request.paredes().size();
        if (cantidadParedes < 1 || cantidadParedes > 20) {
            throw new GeometriaClient.SolicitudInvalidaException("El campo 'paredes' debe tener entre 1 y 20 figuras.");
        }
        if (request.rendimientoM2PorGalon() == null
                || request.rendimientoM2PorGalon().compareTo(BigDecimal.ZERO) <= 0) {
            throw new GeometriaClient.SolicitudInvalidaException("El campo 'rendimientoM2PorGalon' debe ser mayor que 0.");
        }
        for (FiguraRequest figura : request.paredes()) {
            if (figura == null || figura.figura() == null || figura.figura().isBlank()
                    || figura.base() == null || figura.altura() == null) {
                throw new GeometriaClient.SolicitudInvalidaException("Cada pared debe incluir 'figura', 'base' y 'altura'.");
            }
        }
    }

    @ExceptionHandler(GeometriaClient.SolicitudInvalidaException.class)
    public ResponseEntity<ErrorResponse> handleSolicitudInvalida(GeometriaClient.SolicitudInvalidaException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("SOLICITUD_INVALIDA", ex.getMessage()));
    }

    @ExceptionHandler(GeometriaClient.ProveedorRechazoException.class)
    public ResponseEntity<ErrorResponse> handleRechazoProveedor(GeometriaClient.ProveedorRechazoException ex) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse("DATOS_RECHAZADOS", ex.getMessage()));
    }

    @ExceptionHandler(GeometriaClient.ProveedorNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> handleProveedorNoDisponible(GeometriaClient.ProveedorNoDisponibleException ex) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse("PROVEEDOR_NO_DISPONIBLE", ex.getMessage()));
    }
}
