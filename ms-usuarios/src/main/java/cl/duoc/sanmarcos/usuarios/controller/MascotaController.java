package cl.duoc.sanmarcos.usuarios.controller;

import cl.duoc.sanmarcos.usuarios.dto.MascotaRequest;
import cl.duoc.sanmarcos.usuarios.dto.MascotaResponse;
import cl.duoc.sanmarcos.usuarios.service.MascotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/mascotas")
@Tag(name = "Mascotas", description = "Fichas de pacientes: el DUENO gestiona las suyas; RECEPCIONISTA y ADMINISTRADOR todas")
@SecurityRequirement(name = "bearerAuth")
public class MascotaController {
    private final MascotaService service;

    public MascotaController(MascotaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar mascotas",
            description = "DUENO: solo sus mascotas activas. Personal: todas, o las de un dueno con ?duenoId.")
    @ApiResponse(responseCode = "200", description = "Lista de mascotas")
    @ApiResponse(responseCode = "401", description = "Sin token")
    public List<MascotaResponse> listar(@Parameter(description = "Solo personal: filtra por dueno")
                                        @RequestParam(required = false) Long duenoId, Authentication auth) {
        return service.listar(duenoId, auth);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver la ficha de una mascota")
    @ApiResponse(responseCode = "200", description = "Mascota")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "La mascota es de otro dueno")
    @ApiResponse(responseCode = "404", description = "No existe")
    public MascotaResponse obtener(@PathVariable Long id, Authentication auth) {
        return service.obtener(id, auth);
    }

    @PostMapping
    @Operation(summary = "Registrar mascota",
            description = "El DUENO la registra a su nombre. El personal debe indicar duenoId.")
    @ApiResponse(responseCode = "201", description = "Mascota registrada")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o falta duenoId")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "404", description = "Dueno no encontrado")
    public ResponseEntity<MascotaResponse> crear(@Valid @RequestBody MascotaRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req, auth));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar la ficha de una mascota (su dueno o el personal)")
    @ApiResponse(responseCode = "200", description = "Mascota actualizada")
    @ApiResponse(responseCode = "400", description = "Datos invalidos")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "La mascota es de otro dueno")
    @ApiResponse(responseCode = "404", description = "No existe")
    public MascotaResponse actualizar(@PathVariable Long id, @Valid @RequestBody MascotaRequest req,
                                      Authentication auth) {
        return service.actualizar(id, req, auth);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Dar de baja una mascota (borrado logico; conserva su historial)")
    @ApiResponse(responseCode = "204", description = "Desactivada")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "La mascota es de otro dueno")
    @ApiResponse(responseCode = "404", description = "No existe")
    public ResponseEntity<Void> desactivar(@PathVariable Long id, Authentication auth) {
        service.desactivar(id, auth);
        return ResponseEntity.noContent().build();
    }
}
