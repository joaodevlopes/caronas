package br.edu.ifmg.caronas.aplicacao;

/**
 * Lançada quando a carona ou a solicitação pedida não existe.
 */
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
