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

    @Test
    void calcularTiempoPedido_retornaMinutosEntrePrimerYUltimoLog() {
        LogPedido log1 = new LogPedido();
        log1.setIdPedido(1L);
        log1.setFechaCambio(LocalDateTime.now().minusMinutes(30));

        LogPedido log2 = new LogPedido();
        log2.setIdPedido(1L);
        log2.setFechaCambio(LocalDateTime.now());

        when(logPedidoRepository.consultarPorIdPedido(1L))
                .thenReturn(List.of(log1, log2));

        var result = logPedidoUseCase.calcularTiempoPedido(1L);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(30);

        verify(logPedidoRepository).consultarPorIdPedido(1L);
    }

    @Test
    void calcularTiempoPedido_retornaEmptySiNoHayLogs() {
        when(logPedidoRepository.consultarPorIdPedido(99L)).thenReturn(List.of());

        var result = logPedidoUseCase.calcularTiempoPedido(99L);

        assertThat(result).isEmpty();
        verify(logPedidoRepository).consultarPorIdPedido(99L);
    }

    @Test
    void rankingEmpleados_calculaPromedioDeTiemposPorEmpleado() {
        LogPedido log1 = new LogPedido();
        log1.setIdPedido(1L);
        log1.setIdEmpleado(10L);
        log1.setFechaCambio(LocalDateTime.now().minusMinutes(60));

        LogPedido log2 = new LogPedido();
        log2.setIdPedido(1L);
        log2.setIdEmpleado(10L);
        log2.setFechaCambio(LocalDateTime.now());

        LogPedido log3 = new LogPedido();
        log3.setIdPedido(2L);
        log3.setIdEmpleado(20L);
        log3.setFechaCambio(LocalDateTime.now().minusMinutes(30));

        LogPedido log4 = new LogPedido();
        log4.setIdPedido(2L);
        log4.setIdEmpleado(20L);
        log4.setFechaCambio(LocalDateTime.now());

        when(logPedidoRepository.consultarTodos()).thenReturn(List.of(log1, log2, log3, log4));

        var ranking = logPedidoUseCase.rankingEmpleados();

        assertThat(ranking).hasSize(2);
        assertThat(ranking.get(10L)).isEqualTo(60.0);
        assertThat(ranking.get(20L)).isEqualTo(30.0);

        verify(logPedidoRepository).consultarTodos();
    }

    @Test
    void rankingEmpleados_ignoraLogsSinIdPedidoONoTienenEmpleadoFinal() {
        LogPedido log1 = new LogPedido();
        log1.setIdPedido(null); // este se ignora
        log1.setFechaCambio(LocalDateTime.now());

        LogPedido log2 = new LogPedido();
        log2.setIdPedido(1L);
        log2.setIdEmpleado(null); // este también se ignora
        log2.setFechaCambio(LocalDateTime.now());

        when(logPedidoRepository.consultarTodos()).thenReturn(List.of(log1, log2));

        var ranking = logPedidoUseCase.rankingEmpleados();

        assertThat(ranking).isEmpty();
        verify(logPedidoRepository).consultarTodos();
    }

}
