package cl.duoc.levelup.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

public final class CatalogoDtos {

    private CatalogoDtos() {
    }

    public record CategoriaRequest(
        @NotBlank
        @Size(max = 100)
        String nombre,

        @Size(max = 500)
        String descripcion
    ) {
    }

    public record CategoriaResponse(
        Long id,
        String nombre,
        String descripcion
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ProductoRequest(
        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9_-]{1,30}")
        String codigo,

        @NotBlank
        @Size(max = 150)
        String nombre,

        @NotNull
        @Positive
        @Digits(integer = 10, fraction = 0)
        BigDecimal precio,

        @NotNull
        @PositiveOrZero
        Integer stock,

        @Size(max = 1000)
        String descripcion,

        @NotBlank
        @Size(max = 500)
        String imagen,

        @NotBlank
        @Size(max = 100)
        String categoria
    ) {
    }

    public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        BigDecimal precio,
        Integer stock,
        String descripcion,
        String imagen,
        String categoria,
        Long categoriaId
    ) {
    }
}