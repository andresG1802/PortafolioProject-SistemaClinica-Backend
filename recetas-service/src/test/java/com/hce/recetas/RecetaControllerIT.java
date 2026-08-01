package com.hce.recetas;

import com.hce.recetas.dto.CambioEstadoRecetaRequest;
import com.hce.recetas.dto.RecetaRequest;
import com.hce.recetas.model.EstadoReceta;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class RecetaControllerIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void prescribeUnaRecetaYApareceEnElHistorialDelPaciente() {
        UUID pacienteId = UUID.randomUUID();
        RecetaRequest request = new RecetaRequest(
                pacienteId, UUID.randomUUID(), "Amoxicilina 500mg", "1 tableta", "cada 8 horas", 7, "Tomar con alimentos");

        ResponseEntity<RecetaRequest> creada = restTemplate.postForEntity(url("/api/recetas"), request, RecetaRequest.class);
        assertThat(creada.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> historial = restTemplate.getForEntity(url("/api/recetas/paciente/" + pacienteId), String.class);
        assertThat(historial.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(historial.getBody()).contains("Amoxicilina 500mg", "ACTIVA");
    }

    @Test
    void noPermiteCambiarEstadoDeUnaRecetaYaAnulada() {
        RecetaRequest request = new RecetaRequest(
                UUID.randomUUID(), UUID.randomUUID(), "Ibuprofeno 400mg", "1 tableta", "cada 12 horas", 5, null);
        ResponseEntity<RecetaRequest> creada = restTemplate.postForEntity(url("/api/recetas"), request, RecetaRequest.class);
        String id = creada.getHeaders().getLocation() != null
                ? creada.getHeaders().getLocation().toString()
                : null;

        ResponseEntity<String> body = restTemplate.getForEntity(url("/api/recetas/paciente/" + request.pacienteId()), String.class);
        String recetaId = body.getBody().replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        restTemplate.exchange(url("/api/recetas/" + recetaId + "/estado"), HttpMethod.PATCH,
                new org.springframework.http.HttpEntity<>(new CambioEstadoRecetaRequest(EstadoReceta.ANULADA)), String.class);

        ResponseEntity<String> segundoCambio = restTemplate.exchange(url("/api/recetas/" + recetaId + "/estado"), HttpMethod.PATCH,
                new org.springframework.http.HttpEntity<>(new CambioEstadoRecetaRequest(EstadoReceta.DISPENSADA)), String.class);

        assertThat(segundoCambio.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
