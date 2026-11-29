package cl.duoc.sanmarcos.usuarios.config;

import cl.duoc.sanmarcos.usuarios.model.Rol;
import cl.duoc.sanmarcos.usuarios.model.RolNombre;
import cl.duoc.sanmarcos.usuarios.repository.RolRepository;
import cl.duoc.sanmarcos.usuarios.repository.ServicioRepository;
import cl.duoc.sanmarcos.usuarios.repository.UsuarioRepository;
import cl.duoc.sanmarcos.usuarios.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final ServicioRepository servicioRepository;
    private final JdbcTemplate jdbc;

    @Value("${app.seed.habilitado:true}")
    private boolean seedHabilitado;

    @Value("${app.seed.clave:}")
    private String claveSeed;

    public DataInitializer(RolRepository rolRepository, UsuarioRepository usuarioRepository,
                           UsuarioService usuarioService, ServicioRepository servicioRepository,
                           JdbcTemplate jdbc) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.servicioRepository = servicioRepository;
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        for (RolNombre r : RolNombre.values()) {
            if (rolRepository.findByNombre(r.name()).isEmpty()) {
                rolRepository.save(new Rol(r.name(), r.getDescripcion()));
                log.info("Rol creado: {}", r.name());
            }
        }

        estadoCitaComoTexto();

        if (servicioRepository.count() == 0) {
            servicioRepository.saveAll(CatalogoInicial.servicios());
            log.info("Catalogo inicial de servicios cargado");
        }

        if (!seedHabilitado || claveSeed == null || claveSeed.isBlank()) {
            return;
        }
        crearSiNoExiste("Administrador San Marcos", "admin@sanmarcos.cl", RolNombre.ADMINISTRADOR);
        crearSiNoExiste("Rita Recepcion", "recepcion@sanmarcos.cl", RolNombre.RECEPCIONISTA);
        crearSiNoExiste("Ana Duena", "dueno@sanmarcos.cl", RolNombre.DUENO);
    }

    private void estadoCitaComoTexto() {
        Integer esEnum = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() "
                        + "AND table_name = 'citas' AND column_name = 'estado' AND data_type = 'enum'",
                Integer.class);
        if (esEnum != null && esEnum > 0) {
            jdbc.execute("ALTER TABLE citas MODIFY COLUMN estado VARCHAR(20) NOT NULL");
            log.info("Columna citas.estado convertida a VARCHAR(20)");
        }
    }

    private void crearSiNoExiste(String nombre, String email, RolNombre rol) {
        if (!usuarioRepository.existsByEmail(email)) {
            usuarioService.crearUsuario(nombre, email, claveSeed, rol.name());
            log.info("Usuario de prueba creado: {} ({})", email, rol.name());
        }
    }
}
