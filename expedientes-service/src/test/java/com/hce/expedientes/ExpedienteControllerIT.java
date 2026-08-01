package com.hce.expedientes;

import com.hce.expedientes.dto.EntradaExpedienteRequest;
import com.hce.expedientes.model.TipoEntrada;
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

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ExpedienteControllerIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void agregaUnaEntradaYApareceEnElHistorialDelPaciente() {
        UUID pacienteId = UUID.randomUUID();
        EntradaExpedienteRequest request = new EntradaExpedienteRequest(
                pacienteId, TipoEntrada.DIAGNOSTICO, "Hipertension arterial leve",
                UUID.randomUUID(), null);

        ResponseEntity<EntradaExpedienteRequest> creada = restTemplate.postForEntity(
                url("/api/expedientes"), request, EntradaExpedienteRequest.class);

        assertThat(creada.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> historial = restTemplate.getForEntity(
                url("/api/expedientes/paciente/" + pacienteId), String.class);

        assertThat(historial.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(historial.getBody()).contains("Hipertension arterial leve");
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
