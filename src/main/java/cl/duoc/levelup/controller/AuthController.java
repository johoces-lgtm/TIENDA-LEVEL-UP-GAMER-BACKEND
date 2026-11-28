package cl.duoc.levelup.controller;

import cl.duoc.levelup.service.AuthService;
import cl.duoc.levelup.dto.AuthDtos.*;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final AuthService servicio;

    public AuthController(AuthService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/auth/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(
            @Valid @RequestBody RegistroRequest datos) {
        return servicio.registrar(datos);
    }

    @PostMapping("/auth/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest datos) {
        return servicio.login(datos);
    }

    @PostMapping("/auth/refresh")
    @SecurityRequirement(name = "bearerAuth")
    public LoginResponse renovar(@AuthenticationPrincipal Jwt jwt) {
        return servicio.renovar(jwt);
    }

    @GetMapping("/usuarios/me")
    @SecurityRequirement(name = "bearerAuth")
    public UsuarioResponse perfil(@AuthenticationPrincipal Jwt jwt) {
        return servicio.perfil(jwt.getSubject());
    }

    @GetMapping("/usuarios")
    @SecurityRequirement(name = "bearerAuth")
    public List<UsuarioResponse> listar() {
        return servicio.listarUsuarios();
    }

    @GetMapping("/usuarios/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return servicio.obtenerUsuario(id);
    }

    @PutMapping("/usuarios/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public UsuarioResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioGestionRequest datos,
            @AuthenticationPrincipal Jwt jwt) {
        return servicio.actualizarUsuario(id, datos, jwt.getSubject());
    }

    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    public void eliminar(@PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        servicio.desactivarUsuario(id, jwt.getSubject());
    }
}