package cl.duoc.sanmarcos.usuarios.controller;

import cl.duoc.sanmarcos.usuarios.dto.CriticosResponse;
import cl.duoc.sanmarcos.usuarios.dto.DisponibilidadResponse;
import cl.duoc.sanmarcos.usuarios.dto.ReporteAtencionesResponse;
import cl.duoc.sanmarcos.usuarios.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Disponibilidad y reportes", description = "Agenda de bloques, items criticos y reportes de atencion")
@SecurityRequirement(name = "bearerAuth")
public class ReporteController {
    private final ReporteService service;

    public ReporteController(ReporteService service) {
        this.service = service;
    }

    @GetMapping("/disponibilidad")
    @Operation(summary = "Bloques de 30 minutos libres y ocupados de un dia (cualquier usuario con sesion)",
            description = "Atencion de lunes a sabado de 09:00 a 19:00. Un bloque esta ocupado si tiene una cita "
                    + "PENDIENTE, CONFIRMADA o REPROGRAMADA.")
    @ApiResponse(responseCode = "200", description = "Bloques del dia")
    @ApiResponse(responseCode = "400", description = "Fecha con formato invalido")
    @ApiResponse(responseCode = "401", description = "Sin token")
    public DisponibilidadResponse disponibilidad(
            @Parameter(description = "Fecha AAAA-MM-DD", example = "2026-12-20")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return service.disponibilidad(fecha);
    }

    @GetMapping("/reportes/criticos")
    @Operation(summary = "Items criticos de la agenda (RECEPCIONISTA o ADMINISTRADOR)",
            description = "Proximos 7 dias habiles con su ocupacion; un dia es critico si le quedan 5 bloques libres o menos. "
                    + "Incluye citas por confirmar, vacunas vencidas o por vencer y proximos controles.")
    @ApiResponse(responseCode = "200", description = "Items criticos")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "El rol es DUENO")
    public CriticosResponse criticos() {
        return service.criticos();
    }

    @GetMapping("/reportes/atenciones")
    @Operation(summary = "Reporte de atenciones por periodo y pacientes nuevos (solo ADMINISTRADOR)",
            description = "Por defecto, desde el primer dia del mes hasta hoy.")
    @ApiResponse(responseCode = "200", description = "Reporte")
    @ApiResponse(responseCode = "400", description = "Rango de fechas invalido")
    @ApiResponse(responseCode = "401", description = "Sin token")
    @ApiResponse(responseCode = "403", description = "El rol no es ADMINISTRADOR")
    public ReporteAtencionesResponse atenciones(
            @Parameter(example = "2026-12-01") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(example = "2026-12-31") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        LocalDate hoy = LocalDate.now();
        return service.atenciones(desde != null ? desde : hoy.withDayOfMonth(1), hasta != null ? hasta : hoy);
    }
}
