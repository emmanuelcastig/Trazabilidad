package co.com.pragma.api;

import co.com.pragma.api.dto.LogPedidoRequest;
import co.com.pragma.api.dto.LogPedidoResponse;
import co.com.pragma.api.dto.RankingEmpleadoResponse;
import co.com.pragma.api.dto.TiempoPedidoResponse;
import co.com.pragma.usecase.logpedido.LogPedidoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/trazabilidad", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
public class ApiRest {

    private final LogPedidoUseCase logPedidoUseCase;
    private final LogPedidoMapper logPedidoMapper;

    @Operation(
            summary = "Registrar un cambio en el pedido",
            description = "Registra en la trazabilidad un cambio de estado de un pedido (ejemplo: de PENDIENTE a EN_PREPARACION)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cambio registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/registrar")
    public ResponseEntity<Void> registrarCambio(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Objeto con la información del cambio de estado",
                    required = true,
                    content = @Content(schema = @Schema(implementation = LogPedidoRequest.class))
            )
            @RequestBody LogPedidoRequest log) {
        logPedidoUseCase.registrarCambio(logPedidoMapper.toDomain(log));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(
            summary = "Consultar historial de un pedido",
            description = "Devuelve la trazabilidad de cambios de estado para un pedido específico del cliente autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historial encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = LogPedidoResponse.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/historial")
    public ResponseEntity<List<LogPedidoResponse>> consultarHistorial(
            @Parameter(description = "ID del pedido a consultar", example = "123", required = true)
            @RequestParam(name = "idPedido") Long idPedido,
            Authentication authentication){
        Long idCliente = Long.parseLong(authentication.getName());
        var logs = logPedidoUseCase.consultarHistorial(idPedido, idCliente)
                .stream()
                .map(logPedidoMapper::toResponse)
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(logs);
    }
    @Operation(
    summary = "Calcular tiempo total de un pedido",
    description = "Devuelve el tiempo total en minutos desde el primer cambio de estado hasta el último para un pedido específico."
            )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tiempo calculado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TiempoPedidoResponse.class))),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/tiempo")
    public ResponseEntity<TiempoPedidoResponse> tiempoPedido(
            @Parameter(description = "ID del pedido a consultar", example = "123", required = true)
            @RequestParam(name = "idPedido") Long idPedido) {
        return logPedidoUseCase.calcularTiempoPedido(idPedido)
                .map(minutos -> ResponseEntity.status(HttpStatus.OK).body(new TiempoPedidoResponse(minutos)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "Ranking de empleados por eficiencia",
            description = "Genera un ranking de empleados calculando el tiempo promedio en minutos que tardan en completar los pedidos."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ranking generado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RankingEmpleadoResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/ranking")
    public ResponseEntity<List<RankingEmpleadoResponse>> rankingEmpleados() {
        List<RankingEmpleadoResponse> response = logPedidoUseCase.rankingEmpleados()
                .entrySet().stream()
                .map(e -> new RankingEmpleadoResponse(e.getKey(), e.getValue()))
                .toList();

        return ResponseEntity.ok(response);
    }
}
