package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.PedidoDtos.*;
import cl.duoc.levelup.service.PedidoService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
@SecurityRequirement(name = "bearerAuth")
public class PedidoController {

    private final PedidoService servicio;

    public PedidoController(PedidoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(
            @Valid @RequestBody PedidoRequest datos,
            @AuthenticationPrincipal Jwt jwt) {
        return servicio.crear(datos, jwt.getSubject());
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }
}