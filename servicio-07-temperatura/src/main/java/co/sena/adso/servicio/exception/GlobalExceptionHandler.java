package co.sena.adso.servicio.exception;

import co.sena.adso.servicio.dto.ErrorRespuestaDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TemperaturaException.class)
    public ResponseEntity<ErrorRespuestaDTO> manejarErrorDominio(TemperaturaException ex) {
        ErrorRespuestaDTO cuerpo = new ErrorRespuestaDTO(ex.getCodigo(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpo);
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ErrorRespuestaDTO> manejarSolicitudInvalida(Exception ex) {
        ErrorRespuestaDTO cuerpo = new ErrorRespuestaDTO(
                "SOLICITUD_INVALIDA",
                "Falta un campo obligatorio o algún campo tiene un tipo incorrecto."
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpo);
    }
}