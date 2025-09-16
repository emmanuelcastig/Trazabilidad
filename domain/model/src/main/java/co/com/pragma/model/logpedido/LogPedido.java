package co.com.pragma.model.logpedido;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class LogPedido {
    private String id;
    private Long idPedido;
    private Long idCliente;
    private String estadoAnterior;
    private String estadoNuevo;
    private Long idEmpleado;
    private LocalDateTime fechaCambio;
}
