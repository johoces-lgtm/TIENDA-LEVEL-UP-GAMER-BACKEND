package cl.duoc.levelup.controller;

import cl.duoc.levelup.service.CatalogoService;
import cl.duoc.levelup.dto.CatalogoDtos.*;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductoController {

    private final CatalogoService servicio;

    public ProductoController(CatalogoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<ProductoResponse> listar() {
        return servicio.listarProductos();
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return servicio.obtenerProducto(id);
    }

    @GetMapping("/codigo/{codigo}")
    public ProductoResponse obtenerPorCodigo(
        @PathVariable String codigo
    ) {
        return servicio.obtenerPorCodigo(codigo);
    }

    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(
        @Valid @RequestBody ProductoRequest datos
    ) {
        return servicio.crearProducto(datos);
    }

    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ProductoResponse actualizar(
        @PathVariable Long id,
        @Valid @RequestBody ProductoRequest datos
    ) {
        return servicio.actualizarProducto(id, datos);
    }

    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminarProducto(id);
    }
}