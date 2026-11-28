package cl.duoc.levelup.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, precision = 10, scale = 0)
    private BigDecimal precio;

    @Column(nullable = false)
    private Integer stock;

    @Column(length = 1000)
    private String descripcion;

    @Column(nullable = false, length = 500)
    private String imagen;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    protected Producto() {
    }

    public Producto(
        String codigo,
        String nombre,
        BigDecimal precio,
        Integer stock,
        String descripcion,
        String imagen,
        Categoria categoria
    ) {
        this.codigo = codigo;
        actualizar(nombre, precio, stock, descripcion, imagen, categoria);
    }

    public void actualizar(
        String nombre,
        BigDecimal precio,
        Integer stock,
        String descripcion,
        String imagen,
        Categoria categoria
    ) {
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.descripcion = descripcion;
        this.imagen = imagen;
        this.categoria = categoria;
    }

    public void descontarStock(int cantidad) {
        this.stock -= cantidad;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public Integer getStock() {
        return stock;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getImagen() {
        return imagen;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}