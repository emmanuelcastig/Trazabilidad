package co.com.pragma.api;

import co.com.pragma.api.dto.LogPedidoRequest;
import co.com.pragma.api.dto.LogPedidoResponse;
import co.com.pragma.usecase.logpedido.LogPedidoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
}
