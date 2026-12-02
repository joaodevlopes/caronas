package br.edu.ifmg.caronas.service;

/**
 * Dados de uma avaliação que alguém quer registrar.
 *
 * <p>Agrupa os valores num objeto só, em vez de passar 4 parâmetros soltos ao service, onde seria fácil
 * trocar o avaliador pelo avaliado sem perceber.
 */
public record NovaAvaliacao(String avaliadorId, String avaliadoId, int nota, String comentario) {
}
