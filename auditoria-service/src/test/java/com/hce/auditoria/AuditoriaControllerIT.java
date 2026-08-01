package com.hce.auditoria;

import com.hce.auditoria.dto.RegistroAuditoriaRequest;
import com.hce.auditoria.model.AccionAuditoria;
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

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class AuditoriaControllerIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void registraUnEventoYApareceEnElHistorialDeLaEntidad() {
        String entidadId = UUID.randomUUID().toString();
        RegistroAuditoriaRequest request = new RegistroAuditoriaRequest(
                "pacientes-service", "Paciente", entidadId, AccionAuditoria.CREACION,
                "dr.garcia", "Alta de paciente nuevo");

        ResponseEntity<RegistroAuditoriaRequest> creado = restTemplate.postForEntity(
                url("/api/auditoria"), request, RegistroAuditoriaRequest.class);
        assertThat(creado.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> historial = restTemplate.getForEntity(url("/api/auditoria/entidad/" + entidadId), String.class);
        assertThat(historial.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(historial.getBody()).contains("pacientes-service", "CREACION", "dr.garcia");
    }

    @Test
    void listaElHistorialCompletoDeUnServicioOrigen() {
        String servicio = "servicio-prueba-" + UUID.randomUUID();
        RegistroAuditoriaRequest request = new RegistroAuditoriaRequest(
                servicio, "Cita", UUID.randomUUID().toString(), AccionAuditoria.CAMBIO_ESTADO,
                "enf.lopez", "Cita confirmada");
        restTemplate.postForEntity(url("/api/auditoria"), request, RegistroAuditoriaRequest.class);

        ResponseEntity<String> historial = restTemplate.getForEntity(url("/api/auditoria/servicio/" + servicio), String.class);
        assertThat(historial.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(historial.getBody()).contains("CAMBIO_ESTADO", "enf.lopez");
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
