package cl.duoc.levelup.service;

import cl.duoc.levelup.model.Categoria;
import cl.duoc.levelup.model.Producto;

import cl.duoc.levelup.repository.CategoriaRepository;
import cl.duoc.levelup.repository.ProductoRepository;

import cl.duoc.levelup.dto.CatalogoDtos.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CatalogoService(
        CategoriaRepository categorias,
        ProductoRepository productos
    ) {
        this.categorias = categorias;
        this.productos = productos;
    }

    // =========================
    // CATEGORIAS
    // =========================

    public List<CategoriaResponse> listarCategorias() {
        return categorias.findAll(Sort.by("id"))
            .stream()
            .map(this::respuestaCategoria)
            .toList();
    }

    public CategoriaResponse obtenerCategoria(Long id) {
        return respuestaCategoria(buscarCategoria(id));
    }

    @Transactional
    public CategoriaResponse crearCategoria(CategoriaRequest datos) {

        String nombre = datos.nombre().trim();

        if (categorias.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La categoria ya existe."
            );
        }

        Categoria categoria = new Categoria(
            nombre,
            datos.descripcion()
        );

        return respuestaCategoria(categorias.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizarCategoria(
        Long id,
        CategoriaRequest datos
    ) {
        Categoria categoria = buscarCategoria(id);
        String nombre = datos.nombre().trim();

        categorias.findByNombreIgnoreCase(nombre)
            .ifPresent(existente -> {
                if (!existente.getId().equals(id)) {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "La categoria ya existe."
                    );
                }
            });

        categoria.actualizar(
            nombre,
            datos.descripcion()
        );

        return respuestaCategoria(categorias.save(categoria));
    }

    @Transactional
    public void eliminarCategoria(Long id) {

        Categoria categoria = buscarCategoria(id);

        if (productos.existsByCategoria_Id(id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La categoria tiene productos asociados."
            );
        }

        categorias.delete(categoria);
    }

    // =========================
    // PRODUCTOS
    // =========================

    public List<ProductoResponse> listarProductos() {
        return productos.findAll(Sort.by("id"))
            .stream()
            .map(this::respuestaProducto)
            .toList();
    }

    public ProductoResponse obtenerProducto(Long id) {
        return respuestaProducto(buscarProducto(id));
    }

    public ProductoResponse obtenerPorCodigo(String codigo) {

        Producto producto = productos
            .findByCodigoIgnoreCase(codigo)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado."
            ));

        return respuestaProducto(producto);
    }

    @Transactional
    public ProductoResponse crearProducto(ProductoRequest datos) {

        String codigo = datos.codigo()
            .trim()
            .toUpperCase(Locale.ROOT);

        if (productos.existsByCodigoIgnoreCase(codigo)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El codigo de producto ya existe."
            );
        }

        Categoria categoria = buscarCategoriaPorNombre(
            datos.categoria()
        );

        Producto producto = new Producto(
            codigo,
            datos.nombre().trim(),
            datos.precio(),
            datos.stock(),
            datos.descripcion(),
            datos.imagen(),
            categoria
        );

        return respuestaProducto(productos.save(producto));
    }

    @Transactional
    public ProductoResponse actualizarProducto(
        Long id,
        ProductoRequest datos
    ) {
        Producto producto = buscarProductoBloqueado(id);

        if (!producto.getCodigo().equalsIgnoreCase(datos.codigo())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se puede modificar el codigo del producto."
            );
        }

        Categoria categoria = buscarCategoriaPorNombre(
            datos.categoria()
        );

        producto.actualizar(
            datos.nombre().trim(),
            datos.precio(),
            datos.stock(),
            datos.descripcion(),
            datos.imagen(),
            categoria
        );

        return respuestaProducto(productos.save(producto));
    }

    @Transactional
    public void eliminarProducto(Long id) {
        productos.delete(buscarProductoBloqueado(id));
    }

    // =========================
    // METODOS INTERNOS
    // =========================

    private Categoria buscarCategoria(Long id) {
        return categorias.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Categoria no encontrada."
            ));
    }

    private Categoria buscarCategoriaPorNombre(String nombre) {
        return categorias.findByNombreIgnoreCase(nombre.trim())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La categoria indicada no existe."
            ));
    }

    private Producto buscarProductoBloqueado(Long id) {
        return productos.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Producto no encontrado."));
    }

    private Producto buscarProducto(Long id) {
        return productos.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado."
            ));
    }

    private CategoriaResponse respuestaCategoria(Categoria c) {
        return new CategoriaResponse(
            c.getId(),
            c.getNombre(),
            c.getDescripcion()
        );
    }

    private ProductoResponse respuestaProducto(Producto p) {
        return new ProductoResponse(
            p.getId(),
            p.getCodigo(),
            p.getNombre(),
            p.getPrecio(),
            p.getStock(),
            p.getDescripcion(),
            p.getImagen(),
            p.getCategoria().getNombre(),
            p.getCategoria().getId()
        );
    }
}