package br.edu.ifmg.caronas.dto;

import br.edu.ifmg.caronas.entity.Carona;
import java.time.LocalDateTime;
import java.util.List;

/**
 * JSON devolvido com os dados de uma carona.
 */
public record CaronaResponse(
        String id,
        String motoristaId,
        List<String> paradas,
        LocalDateTime saida,
        int vagasTotais,
        int vagasLivres,
        String estado) {

    public static CaronaResponse de(Carona carona) {
        return new CaronaResponse(
                carona.getId(),
                carona.getMotoristaId(),
                carona.getParadas(),
                carona.getSaida(),
                carona.getVagas().total(),
                carona.vagasLivres(),
                carona.getEstado().name());
    }
}
