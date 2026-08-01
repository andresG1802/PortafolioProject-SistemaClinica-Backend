package com.hce.citas;

import com.hce.citas.dto.CitaRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class CitaControllerIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void agendaUnaCitaYApareceEnElHistorialDelPaciente() {
        UUID pacienteId = UUID.randomUUID();
        UUID profesionalId = UUID.randomUUID();
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(3).withNano(0);

        CitaRequest request = new CitaRequest(pacienteId, profesionalId, fechaHora, "Control anual", null);

        ResponseEntity<CitaRequest> creada = restTemplate.postForEntity(url("/api/citas"), request, CitaRequest.class);
        assertThat(creada.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> historial = restTemplate.getForEntity(url("/api/citas/paciente/" + pacienteId), String.class);
        assertThat(historial.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(historial.getBody()).contains("Control anual", "PROGRAMADA");
    }

    @Test
    void rechazaDobleReservaDelMismoProfesionalEnElMismoHorario() {
        UUID profesionalId = UUID.randomUUID();
        LocalDateTime fechaHora = LocalDateTime.now().plusDays(5).withNano(0);

        CitaRequest primera = new CitaRequest(UUID.randomUUID(), profesionalId, fechaHora, "Primera consulta", null);
        CitaRequest segunda = new CitaRequest(UUID.randomUUID(), profesionalId, fechaHora, "Otra consulta", null);

        ResponseEntity<CitaRequest> respuesta1 = restTemplate.postForEntity(url("/api/citas"), primera, CitaRequest.class);
        assertThat(respuesta1.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> respuesta2 = restTemplate.postForEntity(url("/api/citas"), segunda, String.class);
        assertThat(respuesta2.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
