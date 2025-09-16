package co.com.pragma.api.dto;

import lombok.Data;
@Data
public class LogPedidoRequest {
    private String id;
    private Long idPedido;
    private Long idCliente;
    private String estadoAnterior;
    private String estadoNuevo;
    private Long idEmpleado;
}
