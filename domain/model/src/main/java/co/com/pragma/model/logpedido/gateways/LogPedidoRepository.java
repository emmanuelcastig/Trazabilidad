package co.com.pragma.model.logpedido.gateways;

import co.com.pragma.model.logpedido.LogPedido;

import java.util.List;

public interface LogPedidoRepository {
    void registrarCambio(LogPedido logPedido);
    List<LogPedido> consultarHistorial(Long idPedido, Long idCliente);
    List<LogPedido> consultarTodos();
    List<LogPedido> consultarPorIdPedido(Long id);
}
