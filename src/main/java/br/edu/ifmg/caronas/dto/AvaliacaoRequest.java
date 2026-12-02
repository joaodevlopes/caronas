package br.edu.ifmg.caronas.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * JSON que chega quando um participante avalia outro.
 */
public record AvaliacaoRequest(
        @Schema(example = "bruno") String avaliadorId,
        @Schema(example = "ana") String avaliadoId,
        @Schema(example = "5", description = "De 1 a 5") int nota,
        @Schema(example = "Pontual e dirige com cuidado.", description = "Opcional") String comentario) {
}
