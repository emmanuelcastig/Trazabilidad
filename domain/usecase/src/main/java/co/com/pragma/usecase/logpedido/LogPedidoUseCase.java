package co.com.pragma.usecase.logpedido;

import co.com.pragma.model.logpedido.LogPedido;
import co.com.pragma.model.logpedido.gateways.LogPedidoRepository;
import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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

    public Optional<Long> calcularTiempoPedido(Long idPedido) {
        try {
            List<LogPedido> logs = new ArrayList<>(logPedidoRepository.consultarPorIdPedido(idPedido));

            if (logs.isEmpty()) return Optional.empty();

            logs.sort(Comparator.comparing(LogPedido::getFechaCambio));
            LocalDateTime inicio = logs.get(0).getFechaCambio();
            LocalDateTime fin = logs.get(logs.size() - 1).getFechaCambio();

            long minutos = Duration.between(inicio, fin).toMinutes();
            return Optional.of(minutos);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Map<Long, Double> rankingEmpleados() {
        List<LogPedido> logs = logPedidoRepository.consultarTodos();

        // Filtrar los que no tengan idPedido
        Map<Long, List<LogPedido>> logsPorPedido = logs.stream()
                .filter(l -> l.getIdPedido() != null) // evitar null key
                .collect(Collectors.groupingBy(LogPedido::getIdPedido));

        Map<Long, List<Long>> tiemposPorEmpleado = logsPorPedido.values().stream()
                .map(lista -> {
                    lista.sort(Comparator.comparing(LogPedido::getFechaCambio));
                    LocalDateTime inicio = lista.get(0).getFechaCambio();
                    LocalDateTime fin = lista.get(lista.size() - 1).getFechaCambio();
                    long minutos = Duration.between(inicio, fin).toMinutes();
                    Long idEmpleadoFinal = lista.get(lista.size() - 1).getIdEmpleado();
                    if (idEmpleadoFinal == null) return null; // ignorar si no tiene empleado
                    return Map.entry(idEmpleadoFinal, minutos);
                })
                .filter(Objects::nonNull) // quitar los null
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));

        return tiemposPorEmpleado.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().stream().mapToLong(Long::longValue).average().orElse(0)
                ));
    }
}
