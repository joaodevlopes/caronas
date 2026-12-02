package br.edu.ifmg.caronas.service.evento;

/**
 * Algo que aconteceu numa carona e precisa chegar a uma pessoa.
 *
 * @param tipo o que aconteceu
 * @param destinatarioId quem deve ser avisado
 * @param caronaId carona envolvida
 * @param mensagem texto do aviso, em português
 */
public record EventoDaCarona(TipoDeEvento tipo, String destinatarioId, String caronaId, String mensagem) {
}
