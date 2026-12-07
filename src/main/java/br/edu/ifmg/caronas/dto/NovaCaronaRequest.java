package br.edu.ifmg.caronas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * JSON que chega para publicar uma carona.
 */
public record NovaCaronaRequest(
        @Schema(example = "ana") String motoristaId,
        @Schema(example = "[\"Ribeirão das Neves\", \"Venda Nova\", \"Centro\"]") List<String> paradas,
        @Schema(type = "string", example = "2030-01-10T07:00:00",
                description = "Data e hora de saída, sem fuso horário") LocalDateTime saida,
        @Schema(example = "3") int vagas) {
}
