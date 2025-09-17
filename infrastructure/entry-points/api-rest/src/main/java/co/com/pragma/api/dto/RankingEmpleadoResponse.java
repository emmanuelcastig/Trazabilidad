package co.com.pragma.api.dto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RankingEmpleadoResponse {
    private Long idEmpleado;
    private Double tiempoPromedioEnMinutos;
}