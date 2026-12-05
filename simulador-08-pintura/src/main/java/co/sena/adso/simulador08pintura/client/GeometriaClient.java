package co.sena.adso.simulador08pintura.client;

import co.sena.adso.simulador08pintura.dto.AreaResponse;
import co.sena.adso.simulador08pintura.dto.FiguraRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.time.Duration;

@Component
public class GeometriaClient {

    private final RestClient restClient;

    public GeometriaClient(RestClient.Builder builder, @Value("${proveedor.url}") String proveedorUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(2));

        this.restClient = builder
                .baseUrl(proveedorUrl)
                .build();
    }

    public BigDecimal calcularArea(FiguraRequest figura) {
        try {
            AreaResponse respuesta = restClient.post()
                    .uri("/api/geometria/area")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(figura)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        String cuerpo = new String(res.getBody().readAllBytes());
                        throw new ProveedorRechazoException(cuerpo);
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new ProveedorNoDisponibleException("El servicio de matemáticas respondió con error del servidor.");
                    })
                    .body(AreaResponse.class);

            if (respuesta == null || respuesta.area() == null) {
                throw new ProveedorNoDisponibleException("El servicio de matemáticas no devolvió un área válida.");
            }
            return respuesta.area();

        } catch (ResourceAccessException ex) {
            throw new ProveedorNoDisponibleException("El servicio de matemáticas no respondió o superó el tiempo de espera.");
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == HttpStatus.BAD_REQUEST.value()) {
                throw new ProveedorRechazoException(ex.getResponseBodyAsString());
            }
            throw new ProveedorNoDisponibleException("El servicio de matemáticas no está disponible.");
        }
    }

    public static class ProveedorRechazoException extends RuntimeException {
        public ProveedorRechazoException(String message) {
            super(message);
        }
    }

    public static class ProveedorNoDisponibleException extends RuntimeException {
        public ProveedorNoDisponibleException(String message) {
            super(message);
        }
    }

    public static class SolicitudInvalidaException extends RuntimeException {
        public SolicitudInvalidaException(String message) {
            super(message);
        }
    }
}