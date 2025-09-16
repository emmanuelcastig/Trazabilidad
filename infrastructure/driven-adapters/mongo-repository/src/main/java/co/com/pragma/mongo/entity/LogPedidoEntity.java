package co.com.pragma.mongo.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "logs_pedidos")
public class LogPedidoEntity {

    @Id
    private String id;
    private Long idPedido;
    private Long idCliente;
    private String estadoAnterior;
    private String estadoNuevo;
    private Long idEmpleado;
    private LocalDateTime fechaCambio;
}