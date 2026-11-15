package br.edu.ifmg.caronas.exception;

/**
 * Alguém tentou agir sobre algo que não é seu, como aprovar vaga na carona de outro motorista. Vira HTTP 403.
 */
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
