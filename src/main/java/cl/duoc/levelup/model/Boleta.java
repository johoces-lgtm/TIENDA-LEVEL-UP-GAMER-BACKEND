package cl.duoc.levelup.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "boletas")
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private LocalDateTime fecha = LocalDateTime.now();

    @Column(nullable = false, precision = 24, scale = 0)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 24, scale = 0)
    private BigDecimal descuento = BigDecimal.ZERO;

    @Column(nullable = false, precision = 24, scale = 0)
    private BigDecimal total = BigDecimal.ZERO;

    private String estado = "CONFIRMADO";

    protected Boleta() {}

    public Boleta(Usuario usuario) {
        this.usuario = usuario;
    }

    public void calcularTotal(BigDecimal subtotal, BigDecimal descuento) {
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.total = subtotal.subtract(descuento);
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public LocalDateTime getFecha() { return fecha; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDescuento() { return descuento; }
    public BigDecimal getTotal() { return total; }
    public String getEstado() { return estado; }
}