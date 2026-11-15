package br.edu.ifmg.caronas.exception;

/**
 * A carona ou a solicitação pedida não existe. Vira HTTP 404.
 */
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
