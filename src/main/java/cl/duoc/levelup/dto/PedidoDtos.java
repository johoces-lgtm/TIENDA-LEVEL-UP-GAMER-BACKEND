package cl.duoc.levelup.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class PedidoDtos {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ItemRequest(
        @NotNull @Positive Long productoId,
        @NotNull @Positive Integer cantidad
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PedidoRequest(
        @NotEmpty @Size(max = 100)
        List<@NotNull @Valid ItemRequest> items
    ) {}

    public record DetalleResponse(
        Long productoId,
        String codigo,
        String nombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
    ) {}

    public record PedidoResponse(
        Long id,
        LocalDateTime fecha,
        String cliente,
        String correo,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal total,
        String estado,
        List<DetalleResponse> detalles
    ) {}
}