package co.com.pragma.api;

import co.com.pragma.api.dto.LogPedidoRequest;
import co.com.pragma.api.dto.LogPedidoResponse;
import co.com.pragma.model.logpedido.LogPedido;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LogPedidoMapper {
    LogPedido toDomain(LogPedidoRequest request);
    LogPedidoResponse toResponse(LogPedido logPedido);
}
