package co.com.pragma.mongo;

import co.com.pragma.mongo.entity.LogPedidoEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.util.List;

public interface MongoDBRepository extends MongoRepository<LogPedidoEntity, String> , QueryByExampleExecutor<LogPedidoEntity> {
    List<LogPedidoEntity> findByIdPedidoAndIdCliente(Long idPedido, Long idCliente);

    List<LogPedidoEntity> findByIdPedido(Long idPedido);
}
