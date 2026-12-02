package br.edu.ifmg.caronas.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * JSON que chega quando o motorista cancela, inicia ou conclui a carona. Identifica quem está agindo.
 */
public record MotoristaRequest(@Schema(example = "ana") String motoristaId) {
}
