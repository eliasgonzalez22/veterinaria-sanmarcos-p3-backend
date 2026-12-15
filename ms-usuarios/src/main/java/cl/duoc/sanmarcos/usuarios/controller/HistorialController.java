package cl.duoc.sanmarcos.usuarios.controller;

import cl.duoc.sanmarcos.usuarios.dto.*;
import cl.duoc.sanmarcos.usuarios.service.HistorialService;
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
@RequestMapping("/api/v1")
@Tag(name = "Historial clinico", description = "Atenciones, vacunas y avisos de vencimiento")
@SecurityRequirement(name = "bearerAuth")
public class HistorialController {
    private final HistorialService service;

    public HistorialController(HistorialService service) {
        this.service = service;
    }

    @GetMapping("/mascotas/{id}/historial")
    @Operation(summary = "Historial clinico y de vacunacion de una mascota",
            description = "El DUENO solo puede ver el de sus mascotas (403 con una ajena). El personal ve todos.")
    @ApiResponse(responseCode = "200", description = "Ficha, atenciones, vacunas y citas de la mascota")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "La mascota es de otro dueno")
    @ApiResponse(responseCode = "404", description = "No existe")
    public HistorialResponse historial(@PathVariable Long id, Authentication auth) {
        return service.historial(id, auth);
    }

    @PostMapping("/mascotas/{id}/atenciones")
    @Operation(summary = "Registrar una atencion (RECEPCIONISTA o ADMINISTRADOR)",
            description = "Guarda diagnostico, tratamiento, medicamentos, peso, proximo control y vacunas aplicadas. "
                    + "Si se indica citaId, la cita pasa a ATENDIDA.")
    @ApiResponse(responseCode = "201", description = "Atencion registrada")
    @ApiResponse(responseCode = "400", description = "Datos invalidos, cita de otra mascota o cancelada")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "El rol es DUENO")
    @ApiResponse(responseCode = "404", description = "Mascota o cita no encontrada")
    @ApiResponse(responseCode = "409", description = "La cita ya tiene una atencion")
    public ResponseEntity<AtencionResponse> registrarAtencion(@PathVariable Long id,
                                                              @Valid @RequestBody AtencionRequest req,
                                                              Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarAtencion(id, req, auth));
    }

    @PostMapping("/mascotas/{id}/vacunas")
    @Operation(summary = "Registrar una vacuna (RECEPCIONISTA o ADMINISTRADOR)")
    @ApiResponse(responseCode = "201", description = "Vacuna registrada")
    @ApiResponse(responseCode = "400", description = "Datos invalidos o vencimiento anterior a la aplicacion")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "El rol es DUENO")
    @ApiResponse(responseCode = "404", description = "Mascota no encontrada")
    public ResponseEntity<VacunaResponse> registrarVacuna(@PathVariable Long id, @Valid @RequestBody VacunaRequest req,
                                                          Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarVacuna(id, req, auth));
    }

    @GetMapping("/vacunas/por-vencer")
    @Operation(summary = "Avisos de vacunas vencidas o por vencer",
            description = "Toma la ultima dosis de cada vacuna por mascota. DUENO: sus mascotas. Personal: todas.")
    @ApiResponse(responseCode = "200", description = "Vacunas con estado VENCIDA o POR_VENCER y dias restantes")
    @ApiResponse(responseCode = "401", description = "Sin token")
    public List<VacunaResponse> porVencer(@Parameter(description = "Dias de anticipacion del aviso (por defecto 30)")
                                          @RequestParam(defaultValue = "30") int dias, Authentication auth) {
        return service.vacunasPorVencer(Math.max(0, Math.min(dias, 365)), auth);
    }
}
