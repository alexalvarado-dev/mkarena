package com.mkarena;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mkarena.repo.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Smoke test de integración JPA/Flyway contra PostgreSQL real (Testcontainers).
 * Requiere Docker disponible en el entorno de ejecución.
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class PostgresSmokeTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    UsuarioRepository usuarioRepository;

    @Test
    void contextLoadsAndFlywayMigrates() {
        // Flyway debe haber migrado el esquema; la consulta no debe fallar.
        assertTrue(usuarioRepository.count() >= 0);
    }
}
