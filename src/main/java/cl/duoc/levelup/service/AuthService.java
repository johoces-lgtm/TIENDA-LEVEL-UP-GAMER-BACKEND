package cl.duoc.levelup.service;

import cl.duoc.levelup.model.Usuario;
import cl.duoc.levelup.model.Usuario.Rol;
import cl.duoc.levelup.repository.UsuarioRepository;
import cl.duoc.levelup.dto.AuthDtos.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import java.util.List;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager manager;
    private final JwtEncoder jwtEncoder;

    public AuthService(UsuarioRepository usuarios,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager manager,
                       JwtEncoder jwtEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.manager = manager;
        this.jwtEncoder = jwtEncoder;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest datos) {
        String correo = datos.correo().trim().toLowerCase(Locale.ROOT);
        String run = datos.run().toUpperCase(Locale.ROOT);

        if (datos.fechaNacimiento().isAfter(LocalDate.now().minusYears(18))) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Debes ser mayor de edad");
        }

        if (datos.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Contrasena demasiado larga");
        }

        if (usuarios.existsByCorreoIgnoreCase(correo)
                || usuarios.existsByRunIgnoreCase(run)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "El usuario ya existe");
        }

        Usuario usuario = new Usuario(
            run,
            datos.nombre().trim(),
            datos.apellidos().trim(),
            correo,
            passwordEncoder.encode(datos.password()),
            datos.fechaNacimiento(),
            datos.region(),
            datos.comuna(),
            Rol.CLIENTE
        );

        return respuesta(usuarios.save(usuario));
    }

    public LoginResponse login(LoginRequest datos) {
        String correo = datos.username().trim().toLowerCase(Locale.ROOT);

        try {
            manager.authenticate(
                new UsernamePasswordAuthenticationToken(correo, datos.password()));
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        return generarToken(buscarUsuario(correo), Instant.now());
    }

    public LoginResponse renovar(Jwt jwt) {
        Number inicio = jwt.getClaim("inicioSesion");

        if (inicio == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Sesion invalida");
        }

        return generarToken(
            buscarUsuario(jwt.getSubject()),
            Instant.ofEpochSecond(inicio.longValue())
        );
    }

    private LoginResponse generarToken(Usuario usuario, Instant inicio) {
        Instant ahora = Instant.now();
        Instant limite = inicio.plus(8, ChronoUnit.HOURS);
        Instant expiracion = ahora.plus(30, ChronoUnit.MINUTES);

        if (!ahora.isBefore(limite) || !usuario.isActivo()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Sesion expirada");
        }

        if (expiracion.isAfter(limite)) {
            expiracion = limite;
        }

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("levelup")
            .subject(usuario.getCorreo())
            .issuedAt(ahora)
            .expiresAt(expiracion)
            .id(UUID.randomUUID().toString())
            .claim("rol", usuario.getRol().name())
            .claim("inicioSesion", inicio.getEpochSecond())
            .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = jwtEncoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new LoginResponse(token, "Bearer");
    }

    public UsuarioResponse perfil(String correo) {
        return respuesta(buscarUsuario(correo));
    }

    public List<UsuarioResponse> listarUsuarios() {
        return usuarios.findAll().stream()
            .map(this::respuesta).toList();
    }

    public UsuarioResponse obtenerUsuario(Long id) {
        return respuesta(buscarPorId(id));
    }

    @Transactional
    public UsuarioResponse actualizarUsuario(
            Long id, UsuarioGestionRequest datos, String actor) {

        Usuario usuario = buscarPorId(id);

        if (usuario.getCorreo().equalsIgnoreCase(actor)
                && (!datos.activo() || datos.rol() != Rol.ADMIN)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No puedes quitar tus propios permisos administrativos");
        }

        usuario.actualizarGestion(
            datos.nombre().trim(),
            datos.rol(),
            datos.activo()
        );

        return respuesta(usuarios.save(usuario));
    }

    @Transactional
    public void desactivarUsuario(Long id, String actor) {
        Usuario usuario = buscarPorId(id);

        if (usuario.getCorreo().equalsIgnoreCase(actor)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No puedes desactivar tu propia cuenta");
        }

        usuario.actualizarGestion(
            usuario.getNombre(), usuario.getRol(), false);
    }

    private Usuario buscarPorId(Long id) {
        return usuarios.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Usuario buscarUsuario(String correo) {
        return usuarios.findByCorreoIgnoreCase(correo)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }

    private UsuarioResponse respuesta(Usuario u) {
        return new UsuarioResponse(
            u.getId(), u.getNombre(), u.getCorreo(), u.getRol().name(), u.isActivo());
    }
}