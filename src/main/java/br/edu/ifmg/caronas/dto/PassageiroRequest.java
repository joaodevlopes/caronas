package br.edu.ifmg.caronas.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * JSON que chega quando o passageiro desiste do pedido. Identifica quem está agindo.
 */
public record PassageiroRequest(@Schema(example = "bruno") String passageiroId) {
}
