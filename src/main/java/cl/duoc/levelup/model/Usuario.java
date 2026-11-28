package cl.duoc.levelup.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "usuarios")
public class Usuario {

    public enum Rol {
        ADMIN, VENDEDOR, CLIENTE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String run;

    @Column(nullable = false)
    private String nombre;

    private String apellidos;

    @Column(nullable = false, unique = true)
    private String correo;

    @Column(nullable = false)
    private String passwordHash;

    private LocalDate fechaNacimiento;
    private String region;
    private String comuna;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    private boolean activo = true;

    protected Usuario() {
    }

    public Usuario(String run, String nombre, String apellidos,
                   String correo, String passwordHash,
                   LocalDate fechaNacimiento, String region,
                   String comuna, Rol rol) {
        this.run = run;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.fechaNacimiento = fechaNacimiento;
        this.region = region;
        this.comuna = comuna;
        this.rol = rol;
    }

    public void actualizarGestion(String nombre, Rol rol, boolean activo) {
        this.nombre = nombre;
        this.rol = rol;
        this.activo = activo;
    }

    public Long getId() { return id; }
    public String getRun() { return run; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getCorreo() { return correo; }
    public String getPasswordHash() { return passwordHash; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getRegion() { return region; }
    public String getComuna() { return comuna; }
    public Rol getRol() { return rol; }
    public boolean isActivo() { return activo; }
}