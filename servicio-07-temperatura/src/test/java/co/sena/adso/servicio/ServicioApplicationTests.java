package co.sena.adso.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.sena.adso.servicio.controller.TemperaturaController;
import co.sena.adso.servicio.dto.RespuestaConversionDTO;
import co.sena.adso.servicio.dto.SolicitudConversionDTO;
import co.sena.adso.servicio.exception.GlobalExceptionHandler;
import co.sena.adso.servicio.service.TemperaturaService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = TemperaturaController.class)
@Import({TemperaturaService.class, GlobalExceptionHandler.class})
class TemperaturaServicioTest {

    private static final String ENDPOINT_CONVERTIR = "/api/temperatura/convertir";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private TemperaturaService temperaturaService;

    @BeforeEach
    void setUp() {
        temperaturaService = new TemperaturaService();
    }

    @Nested
    @DisplayName("Pruebas unitarias directas de TemperaturaService")
    class PruebasUnitarias {

        @Test
        @DisplayName("Convierte 100 C a 212.00 F usando BigDecimal")
        void convierteCelsiusAFahrenheit() {
            SolicitudConversionDTO solicitud = new SolicitudConversionDTO(
                    new BigDecimal("100"), "C", "F");

            RespuestaConversionDTO respuesta = temperaturaService.convertir(solicitud);

            assertThat(respuesta.resultado()).isEqualByComparingTo(new BigDecimal("212.00"));
        }

        @Test
        @DisplayName("Convierte 0 C a 273.15 K y 0 K a -273.15 C (valor cero y cero absoluto exacto)")
        void convierteCeroYLimiteCeroAbsoluto() {
            RespuestaConversionDTO ceroCelsiusAKelvin = temperaturaService.convertir(
                    new SolicitudConversionDTO(BigDecimal.ZERO, "C", "K"));
            RespuestaConversionDTO ceroKelvinACelsius = temperaturaService.convertir(
                    new SolicitudConversionDTO(BigDecimal.ZERO, "K", "C"));

            assertThat(ceroCelsiusAKelvin.resultado().compareTo(new BigDecimal("273.15"))).isEqualTo(0);
            assertThat(ceroKelvinACelsius.resultado().compareTo(new BigDecimal("-273.15"))).isEqualTo(0);
        }

        @Test
        @DisplayName("Acepta valores negativos válidos y límite exacto en Fahrenheit (-459.67 F)")
        void aceptaValoresNegativosValidos() {
            RespuestaConversionDTO bajoCeroCelsius = temperaturaService.convertir(
                    new SolicitudConversionDTO(new BigDecimal("-40"), "C", "F"));
            RespuestaConversionDTO ceroAbsolutoFahrenheit = temperaturaService.convertir(
                    new SolicitudConversionDTO(new BigDecimal("-459.67"), "F", "C"));

            assertThat(bajoCeroCelsius.resultado()).isEqualByComparingTo(new BigDecimal("-40.00"));
            assertThat(ceroAbsolutoFahrenheit.resultado()).isEqualByComparingTo(new BigDecimal("-273.15"));
        }

        @Test
        @DisplayName("Redondea exactamente en la mitad (.xx5 -> sube con HALF_UP)")
        void redondeaMitadHaciaArribaConHalfUp() {
            // 1.005 C -> K = 1.005 + 273.15 = 274.155 -> HALF_UP a 2 decimales = 274.16
            RespuestaConversionDTO respuesta = temperaturaService.convertir(
                    new SolicitudConversionDTO(new BigDecimal("1.005"), "C", "K"));

            assertThat(respuesta.resultado()).isEqualByComparingTo(new BigDecimal("274.16"));
        }
    }

    @Nested
    @DisplayName("Pruebas de integración HTTP con MockMvc")
    class PruebasIntegracionMockMvc {

        @Test
        @DisplayName("POST /api/temperatura/convertir devuelve 200 y resultado correcto para 100 C -> F")
        void endpointConvertirExitoso() throws Exception {
            String body = objectMapper.writeValueAsString(
                    new SolicitudConversionDTO(new BigDecimal("100"), "C", "F"));

            mockMvc.perform(post(ENDPOINT_CONVERTIR)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.resultado").value(212.0))
                    .andExpect(jsonPath("$.codigo").doesNotExist());
        }

        @Test
        @DisplayName("Error 400 ESCALA_DESCONOCIDA cuando la escala no es C, F ni K")
        void errorEscalaDesconocida() throws Exception {
            String json = """
                    {"valor": 25, "de": "R", "a": "C"}
                    """;

            mockMvc.perform(post(ENDPOINT_CONVERTIR)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.codigo").value("ESCALA_DESCONOCIDA"))
                    .andExpect(jsonPath("$.mensaje").isNotEmpty());
        }

        @Test
        @DisplayName("Error 400 BAJO_CERO_ABSOLUTO cuando está por debajo de -273.15 C")
        void errorBajoCeroAbsoluto() throws Exception {
            String json = """
                    {"valor": -273.16, "de": "C", "a": "K"}
                    """;

            mockMvc.perform(post(ENDPOINT_CONVERTIR)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.codigo").value("BAJO_CERO_ABSOLUTO"))
                    .andExpect(jsonPath("$.mensaje").isNotEmpty());
        }

        @Test
        @DisplayName("Error 400 SOLICITUD_INVALIDA cuando falta un campo o el tipo es incorrecto")
        void errorSolicitudInvalida() throws Exception {
            String jsonTipoIncorrecto = """
                    {"valor": "no-es-numero", "de": "C", "a": "F"}
                    """;

            mockMvc.perform(post(ENDPOINT_CONVERTIR)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonTipoIncorrecto))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                    .andExpect(jsonPath("$.mensaje").isNotEmpty());
        }
    }
}