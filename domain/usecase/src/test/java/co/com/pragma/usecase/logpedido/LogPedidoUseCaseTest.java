package co.com.pragma.usecase.logpedido;

import co.com.pragma.model.logpedido.LogPedido;
import co.com.pragma.model.logpedido.gateways.LogPedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class LogPedidoUseCaseTest {

    private LogPedidoRepository logPedidoRepository;
    private LogPedidoUseCase logPedidoUseCase;

    @BeforeEach
    void setUp() {
        logPedidoRepository = mock(LogPedidoRepository.class);
        logPedidoUseCase = new LogPedidoUseCase(logPedidoRepository);
    }

    @Test
    void registrarCambio_agregaFechaYDelegarEnRepositorio() {
        LogPedido log = new LogPedido();
        log.setIdPedido(1L);
        log.setIdCliente(100L);
        log.setEstadoAnterior("PENDIENTE");
        log.setEstadoNuevo("EN_PREPARACION");

        logPedidoUseCase.registrarCambio(log);

        assertThat(log.getFechaCambio()).isNotNull();
        assertThat(log.getFechaCambio()).isBeforeOrEqualTo(LocalDateTime.now());

        verify(logPedidoRepository).registrarCambio(log);
    }

    @Test
    void consultarHistorial_retornaListaDesdeRepositorio() {
        LogPedido log1 = new LogPedido();
        log1.setIdPedido(1L);
        log1.setIdCliente(100L);
        log1.setEstadoAnterior("PENDIENTE");
        log1.setEstadoNuevo("EN_PREPARACION");

        LogPedido log2 = new LogPedido();
        log2.setIdPedido(1L);
        log2.setIdCliente(100L);
        log2.setEstadoAnterior("EN_PREPARACION");
        log2.setEstadoNuevo("LISTO");

        when(logPedidoRepository.consultarHistorial(1L, 100L))
                .thenReturn(List.of(log1, log2));

        List<LogPedido> result = logPedidoUseCase.consultarHistorial(1L, 100L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getEstadoAnterior()).isEqualTo("PENDIENTE");
        assertThat(result.get(1).getEstadoNuevo()).isEqualTo("LISTO");

        verify(logPedidoRepository).consultarHistorial(1L, 100L);
    }
}
