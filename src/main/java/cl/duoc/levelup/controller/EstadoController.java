package cl.duoc.levelup.controller;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/estado")
public class EstadoController {

    private final JdbcTemplate jdbcTemplate;

    public EstadoController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public Map<String, String> consultarEstado() {

        jdbcTemplate.queryForObject(
            "SELECT 1",
            Integer.class
        );

        return Map.of(
            "aplicacion", "Level-Up Gamer",
            "backend", "OPERATIVO",
            "baseDatos", "CONECTADA"
        );
    }
}
