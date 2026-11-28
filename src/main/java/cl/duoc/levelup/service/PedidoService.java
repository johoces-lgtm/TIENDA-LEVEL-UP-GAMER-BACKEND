package cl.duoc.levelup.service;

import cl.duoc.levelup.model.*;
import cl.duoc.levelup.repository.*;
import cl.duoc.levelup.dto.PedidoDtos.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class PedidoService {

    private final BoletaRepository boletas;
    private final DetalleBoletaRepository detalles;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public PedidoService(BoletaRepository boletas,
                         DetalleBoletaRepository detalles,
                         ProductoRepository productos,
                         UsuarioRepository usuarios) {
        this.boletas = boletas;
        this.detalles = detalles;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Transactional
    public PedidoResponse crear(PedidoRequest datos, String correo) {

        Usuario usuario = usuarios.findByCorreoIgnoreCase(correo)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        Map<Long, Long> cantidades = new TreeMap<>();

        for (ItemRequest item : datos.items()) {
            cantidades.merge(
                item.productoId(),
                item.cantidad().longValue(),
                Long::sum
            );
        }

        Boleta boleta = boletas.save(new Boleta(usuario));

        BigDecimal subtotal = BigDecimal.ZERO;

        for (var item : cantidades.entrySet()) {

            Producto producto = productos.findByIdForUpdate(item.getKey())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Producto no encontrado"));

            if (item.getValue() > producto.getStock()) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stock insuficiente: " + producto.getNombre());
            }

            int cantidad = item.getValue().intValue();

            producto.descontarStock(cantidad);

            DetalleBoleta detalle = new DetalleBoleta(
                boleta, producto, cantidad);

            detalles.save(detalle);

            subtotal = subtotal.add(detalle.getSubtotal());
        }

        String email = usuario.getCorreo().toLowerCase(Locale.ROOT);

        boolean descuentoDuoc =
            email.endsWith("@duoc.cl") ||
            email.endsWith("@profesor.duoc.cl");

        BigDecimal descuento = descuentoDuoc
            ? subtotal.multiply(new BigDecimal("0.20"))
                .setScale(0, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        boleta.calcularTotal(subtotal, descuento);

        return respuesta(boleta);
    }

    public List<PedidoResponse> listar() {
        return boletas.findAll(Sort.by(Sort.Direction.DESC, "id"))
            .stream()
            .map(this::respuesta)
            .toList();
    }

    public PedidoResponse obtener(Long id) {
        Boleta boleta = boletas.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Boleta no encontrada"));

        return respuesta(boleta);
    }

    private PedidoResponse respuesta(Boleta b) {

        List<DetalleResponse> items =
            detalles.findByBoleta_IdOrderByIdAsc(b.getId())
                .stream()
                .map(d -> new DetalleResponse(
                    d.getProducto().getId(),
                    d.getCodigoProducto(),
                    d.getNombreProducto(),
                    d.getCantidad(),
                    d.getPrecioUnitario(),
                    d.getSubtotal()
                ))
                .toList();

        return new PedidoResponse(
            b.getId(),
            b.getFecha(),
            b.getUsuario().getNombre(),
            b.getUsuario().getCorreo(),
            b.getSubtotal(),
            b.getDescuento(),
            b.getTotal(),
            b.getEstado(),
            items
        );
    }
}