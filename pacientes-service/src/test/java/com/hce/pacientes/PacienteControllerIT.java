package com.hce.pacientes;

import com.hce.pacientes.dto.PacienteRequest;
import com.hce.pacientes.model.Genero;
import com.hce.pacientes.model.TipoDocumento;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class PacienteControllerIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void creaYObtieneUnPaciente() {
        PacienteRequest request = new PacienteRequest(
                "Ana", "Torres", TipoDocumento.DNI, "12345678",
                LocalDate.of(1990, 5, 20), Genero.FEMENINO,
                "999888777", "ana.torres@example.com", "Av. Siempre Viva 123");

        ResponseEntity<PacienteRequest> creado = restTemplate.postForEntity(
                url("/api/pacientes"), request, PacienteRequest.class);

        assertThat(creado.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> listado = restTemplate.getForEntity(url("/api/pacientes"), String.class);
        assertThat(listado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listado.getBody()).contains("Ana", "Torres", "12345678");
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
