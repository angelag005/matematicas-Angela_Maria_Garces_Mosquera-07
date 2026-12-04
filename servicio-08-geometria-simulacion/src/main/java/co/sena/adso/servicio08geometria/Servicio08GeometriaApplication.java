package co.sena.adso.servicio08geometria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@SpringBootApplication
@RestController
public class Servicio08GeometriaApplication {

    public static void main(String[] args) {
        SpringApplication.run(Servicio08GeometriaApplication.class, args);
    }

    @PostMapping("/api/geometria/area")
    public Map<String, Object> areaFija(@RequestBody Map<String, Object> body) {
        return Map.of("area", new BigDecimal("6.2"));
    }
}