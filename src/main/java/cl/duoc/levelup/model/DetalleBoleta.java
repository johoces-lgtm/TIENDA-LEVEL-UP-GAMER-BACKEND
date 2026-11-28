package cl.duoc.levelup.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "detalles_boleta")
public class DetalleBoleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "boleta_id")
    private Boleta boleta;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    private String codigoProducto;
    private String nombreProducto;

    private Integer cantidad;

    @Column(nullable = false, precision = 10, scale = 0)
    private BigDecimal precioUnitario;

    protected DetalleBoleta() {}

    public DetalleBoleta(Boleta boleta, Producto producto, Integer cantidad) {
        this.boleta = boleta;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio();
        this.codigoProducto = producto.getCodigo();
        this.nombreProducto = producto.getNombre();
    }

    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public String getCodigoProducto() { return codigoProducto; }
    public String getNombreProducto() { return nombreProducto; }
    public Integer getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}