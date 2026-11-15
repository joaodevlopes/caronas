package br.edu.ifmg.caronas.dto;

/**
 * JSON devolvido quando algo dá errado, com a explicação em português.
 */
public record ErroResponse(String mensagem) {
}
