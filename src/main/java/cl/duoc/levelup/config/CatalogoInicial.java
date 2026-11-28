package cl.duoc.levelup.config;

import cl.duoc.levelup.dto.CatalogoDtos.*;
import cl.duoc.levelup.repository.CategoriaRepository;
import cl.duoc.levelup.repository.ProductoRepository;
import cl.duoc.levelup.service.CatalogoService;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@ConditionalOnProperty(
    name = "app.seed-catalogo",
    havingValue = "true"
)
public class CatalogoInicial implements ApplicationRunner {

    private final CatalogoService servicio;
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CatalogoInicial(
        CatalogoService servicio,
        CategoriaRepository categorias,
        ProductoRepository productos
    ) {
        this.servicio = servicio;
        this.categorias = categorias;
        this.productos = productos;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        if (categorias.count() > 0 || productos.count() > 0) {
            System.out.println("Catalogo inicial omitido: ya existen datos.");
            return;
        }

        List<String> nombres = List.of(
            "Juegos de Mesa",
            "Accesorios",
            "Consolas",
            "Computadores Gamer",
            "Sillas Gamers",
            "Mouse",
            "Mousepad",
            "Poleras Personalizadas"
        );

        for (String nombre : nombres) {
            servicio.crearCategoria(
                new CategoriaRequest(nombre, "")
            );
        }

        agregar(
            "J001", "Juegos de Mesa", "Catan",
            29990, 15,
            "Un clásico juego de estrategia donde los jugadores compiten por colonizar la isla de Catan.",
            "catan.jpg"
        );

        agregar(
            "J002", "Juegos de Mesa", "Carcassonne",
            24990, 8,
            "Un juego de colocación de fichas donde los jugadores construyen el paisaje medieval.",
            "carcassonne.jpg"
        );

        agregar(
            "A001", "Accesorios", "Control Xbox Series X",
            59990, 20,
            "Control inalámbrico ergonométrico con agarre texturizado y alta sensibilidad.",
            "control-xbox.jpg"
        );

        agregar(
            "A002", "Accesorios", "Auriculares HyperX Cloud II",
            79990, 12,
            "Auriculares gamer con sonido envolvente 7.1 y micrófono cancelador de ruido.",
            "hyperx-cloud2.jpg"
        );

        agregar(
            "CO001", "Consolas", "PlayStation 5",
            549900, 5,
            "Consola de última generación con tiempos de carga ultra rápidos y SSD.",
            "ps5.jpg"
        );

        agregar(
            "CP001", "Computadores Gamer", "PC Gamer ASUS ROG Strix",
            1299900, 3,
            "Rendimiento extremo para juegos competitivos y tareas exigentes.",
            "pc-asus.jpg"
        );

        agregar(
            "SG001", "Sillas Gamers", "Silla Gamer Secretlab Titan",
            349900, 4,
            "Diseñada para brindar soporte ergonómico inigualable durante largas sesiones.",
            "silla-secretlab.jpg"
        );

        agregar(
            "MS001", "Mouse", "Mouse Logitech G502 HERO",
            49990, 15,
            "Sensor óptico de alta precisión HERO 25K con pesas ajustables.",
            "logitech-g502.jpg"
        );

        agregar(
            "MP001", "Mousepad", "Mousepad Razer Goliathus",
            29990, 25,
            "Área de juego amplia con superficie textil y bordes iluminados.",
            "razer-goliathus.jpg"
        );

        agregar(
            "PO001", "Poleras Personalizadas", "Polera Gamer Level-Up",
            14990, 50,
            "Camiseta de algodón cómoda y estilizada con estampado gamer.",
            "polera-levelup.jpg"
        );

        System.out.println(
            "Catalogo inicial cargado: 8 categorias y 10 productos."
        );
    }

    private void agregar(
        String codigo,
        String categoria,
        String nombre,
        long precio,
        int stock,
        String descripcion,
        String imagen
    ) {
        servicio.crearProducto(
            new ProductoRequest(
                codigo,
                nombre,
                BigDecimal.valueOf(precio),
                stock,
                descripcion,
                "assets/img/" + imagen,
                categoria
            )
        );
    }
}