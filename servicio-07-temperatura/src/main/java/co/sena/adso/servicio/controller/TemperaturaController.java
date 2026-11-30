package co.sena.adso.servicio.controller;

import co.sena.adso.servicio.dto.RespuestaConversionDTO;
import co.sena.adso.servicio.dto.SolicitudConversionDTO;
import co.sena.adso.servicio.service.TemperaturaService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
// le puse convertir a la URL
@RequestMapping("/api/temperatura/convertir")
public class TemperaturaController {

    private final TemperaturaService temperaturaService;

    public TemperaturaController(TemperaturaService temperaturaService) {
        this.temperaturaService = temperaturaService;
    }

    // esto tenia value = (/convertir) y se lo quite
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<RespuestaConversionDTO> convertir(
            @Valid @RequestBody SolicitudConversionDTO solicitud
    ) {
        return ResponseEntity.ok(temperaturaService.convertir(solicitud));
    }
}