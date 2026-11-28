package cl.duoc.levelup.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class AuthDtos {

    public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
    ) {}

    public record LoginResponse(
        String accessToken,
        String tokenType
    ) {}

    public record RegistroRequest(
        @NotBlank
        @Pattern(regexp = "[0-9]{6,8}[0-9kK]")
        String run,

        @NotNull @Past LocalDate fechaNacimiento,
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email @Size(max = 150) String correo,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank String region,
        @NotBlank String comuna
    ) {}

    public record UsuarioGestionRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotNull cl.duoc.levelup.model.Usuario.Rol rol,
        @NotNull Boolean activo
    ) {}

    public record UsuarioResponse(
        Long id,
        String nombre,
        String correo,
        String rol,
        boolean activo
    ) {}
}