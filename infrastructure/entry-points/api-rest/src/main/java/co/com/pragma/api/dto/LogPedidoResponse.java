package co.com.pragma.api.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LogPedidoResponse {
    private String id;
    private Long idPedido;
    private String estadoAnterior;
    private String estadoNuevo;
    private Long idEmpleado;
    private LocalDateTime fechaCambio;
}
