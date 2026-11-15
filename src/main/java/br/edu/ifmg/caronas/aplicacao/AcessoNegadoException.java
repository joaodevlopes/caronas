package br.edu.ifmg.caronas.aplicacao;

/**
 * Lançada quando alguém tenta agir sobre algo que não é seu, como aprovar vaga na carona de outro motorista.
 */
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
