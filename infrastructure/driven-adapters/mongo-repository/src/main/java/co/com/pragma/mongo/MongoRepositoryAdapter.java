package co.com.pragma.mongo;

import co.com.pragma.model.logpedido.LogPedido;
import co.com.pragma.model.logpedido.gateways.LogPedidoRepository;
import co.com.pragma.mongo.entity.LogPedidoEntity;
import co.com.pragma.mongo.helper.AdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MongoRepositoryAdapter extends AdapterOperations<LogPedido, LogPedidoEntity, String, MongoDBRepository>
 implements LogPedidoRepository
{

    public MongoRepositoryAdapter(MongoDBRepository repository, ObjectMapper mapper) {

        super(repository, mapper, d -> mapper.map(d, LogPedido.class));
    }

    @Override
    public void registrarCambio(LogPedido logPedido) {
        repository.save(toData(logPedido));
    }

    @Override
    public List<LogPedido> consultarHistorial(Long idPedido, Long idCliente) {
        return repository.findByIdPedidoAndIdCliente(idPedido,idCliente).stream().map(this::toEntity).toList();
    }

    @Override
    public List<LogPedido> consultarTodos() {
        return repository.findAll().stream().map(this::toEntity).toList();
    }

    @Override
    public List<LogPedido> consultarPorIdPedido(Long id) {
        return repository.findByIdPedido(id).stream().map(this::toEntity).toList();
    }
}
