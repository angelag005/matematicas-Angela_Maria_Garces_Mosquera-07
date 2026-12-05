package co.sena.adso.simulador08pintura;

import co.sena.adso.simulador08pintura.client.GeometriaClient;
import co.sena.adso.simulador08pintura.controller.SimuladorPinturaController;
import co.sena.adso.simulador08pintura.dto.ErrorResponse;
import co.sena.adso.simulador08pintura.dto.FiguraRequest;
import co.sena.adso.simulador08pintura.dto.PinturaRequest;
import co.sena.adso.simulador08pintura.dto.PinturaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class SimuladorPinturaControllerTest {

    private MockRestServiceServer mockServer;
    private SimuladorPinturaController controller;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        this.mockServer = MockRestServiceServer.bindTo(builder).build();
        GeometriaClient client = new GeometriaClient(builder, "http://localhost:8080");
        this.controller = new SimuladorPinturaController(client);
    }

    @Test
    void casoExitoso_retorna200YCalculaGalonesHaciaArriba() {
        mockServer.expect(requestTo("http://localhost:8080/api/geometria/area"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"area\": 10.0}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("http://localhost:8080/api/geometria/area"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"area\": 2.4}", MediaType.APPLICATION_JSON));

        PinturaRequest request = new PinturaRequest(
                List.of(
                        new FiguraRequest("RECTANGULO", new BigDecimal("4"), new BigDecimal("2.5")),
                        new FiguraRequest("TRIANGULO", new BigDecimal("4"), new BigDecimal("1.2"))
                ),
                new BigDecimal("35")
        );

        var response = controller.simular(request);
        PinturaResponse body = (PinturaResponse) response.getBody();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new BigDecimal("12.4"), body.areaTotal());
        assertEquals(1L, body.galones());
        mockServer.verify();
    }

    @Test
    void validacionInvalida_retorna400SinLlamarAlProveedor() {
        PinturaRequest request = new PinturaRequest(List.of(), new BigDecimal("35"));

        var response = controller.handleSolicitudInvalida(
                assertInvalid(() -> controller.simular(request))
        );

        ErrorResponse error = (ErrorResponse) response.getBody();
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("SOLICITUD_INVALIDA", error.codigo());
        mockServer.verify();
    }

    @Test
    void proveedorResponde400_retorna422ConMensajeDelProveedor() {
        mockServer.expect(requestTo("http://localhost:8080/api/geometria/area"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("Medida inválida"));

        PinturaRequest request = new PinturaRequest(
                List.of(new FiguraRequest("RECTANGULO", new BigDecimal("-1"), new BigDecimal("2"))),
                new BigDecimal("35")
        );

        GeometriaClient.ProveedorRechazoException ex = org.junit.jupiter.api.Assertions.assertThrows(
                GeometriaClient.ProveedorRechazoException.class,
                () -> controller.simular(request)
        );
        var response = controller.handleRechazoProveedor(ex);
        ErrorResponse error = (ErrorResponse) response.getBody();

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
        assertEquals("DATOS_RECHAZADOS", error.codigo());
        assertEquals("Medida inválida", error.mensaje());
        mockServer.verify();
    }

    @Test
    void proveedorResponde500_retorna503() {
        mockServer.expect(requestTo("http://localhost:8080/api/geometria/area"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        PinturaRequest request = new PinturaRequest(
                List.of(new FiguraRequest("RECTANGULO", new BigDecimal("4"), new BigDecimal("2.5"))),
                new BigDecimal("35")
        );

        GeometriaClient.ProveedorNoDisponibleException ex = org.junit.jupiter.api.Assertions.assertThrows(
                GeometriaClient.ProveedorNoDisponibleException.class,
                () -> controller.simular(request)
        );
        var response = controller.handleProveedorNoDisponible(ex);
        ErrorResponse error = (ErrorResponse) response.getBody();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("PROVEEDOR_NO_DISPONIBLE", error.codigo());
        mockServer.verify();
    }

    private GeometriaClient.SolicitudInvalidaException assertInvalid(Runnable action) {
        return org.junit.jupiter.api.Assertions.assertThrows(
                GeometriaClient.SolicitudInvalidaException.class,
                action::run
        );
    }
}

