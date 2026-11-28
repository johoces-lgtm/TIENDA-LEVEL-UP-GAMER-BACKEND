package cl.duoc.levelup.controller;

import cl.duoc.levelup.service.CatalogoService;
import cl.duoc.levelup.dto.CatalogoDtos.*;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@CrossOrigin(origins = "http://localhost:3000")
public class CategoriaController {

    private final CatalogoService servicio;

    public CategoriaController(CatalogoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<CategoriaResponse> listar() {
        return servicio.listarCategorias();
    }

    @GetMapping("/{id}")
    public CategoriaResponse obtener(@PathVariable Long id) {
        return servicio.obtenerCategoria(id);
    }

    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crear(
        @Valid @RequestBody CategoriaRequest datos
    ) {
        return servicio.crearCategoria(datos);
    }

    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public CategoriaResponse actualizar(
        @PathVariable Long id,
        @Valid @RequestBody CategoriaRequest datos
    ) {
        return servicio.actualizarCategoria(id, datos);
    }

    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminarCategoria(id);
    }
}