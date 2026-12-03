package com.mkarena;

import com.mkarena.domain.Accion;
import com.mkarena.domain.Luchador;
import com.mkarena.domain.Movimiento;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base de pruebas de integración contra PostgreSQL 16 real (Testcontainers).
 * El contenedor es estático y se comparte entre las clases para no arrancar una BD por prueba.
 * Requiere Docker; en CI lo provee el runner de GitHub Actions.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
public abstract class PostgresIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    protected MockMvc mvc;

    /** Luchador de prueba con los tres golpes que exige el dominio. */
    protected static Luchador luchador(String nombre, String estilo) {
        Luchador l = new Luchador(nombre, estilo, 100, 12, 9, 10, "Ficha de prueba");
        l.getMovimientos().add(new Movimiento(l, "Golpe rápido", Accion.LIGERO, 8));
        l.getMovimientos().add(new Movimiento(l, "Golpe pesado", Accion.FUERTE, 15));
        l.getMovimientos().add(new Movimiento(l, "Especial", Accion.ESPECIAL, 25));
        return l;
    }

    protected static String repetir(String valor, int veces) {
        return valor.repeat(Math.max(0, veces));
    }
}
