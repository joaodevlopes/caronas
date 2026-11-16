package br.edu.ifmg.caronas.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * JSON que chega quando o motorista aprova ou recusa um pedido. Identifica quem está respondendo.
 */
public record RespostaDoMotoristaRequest(@Schema(example = "ana") String motoristaId) {
}
