package co.com.pragma.usecase.logpedido;

import co.com.pragma.model.logpedido.LogPedido;
import co.com.pragma.model.logpedido.gateways.LogPedidoRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
public class LogPedidoUseCase {
    private final LogPedidoRepository logPedidoRepository;

    public void registrarCambio(LogPedido logPedido) {
        logPedido.setFechaCambio(LocalDateTime.now());
        logPedidoRepository.registrarCambio(logPedido);
    }

    public List<LogPedido> consultarHistorial(Long idPedido, Long idCliente) {
        return logPedidoRepository.consultarHistorial(idPedido, idCliente);
    }
}
