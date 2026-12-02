package br.edu.ifmg.caronas.exception;

/**
 * Uma regra de negócio foi quebrada, como pedir vaga em carona lotada. Vira HTTP 400.
 */
public class RegraVioladaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraVioladaException(String mensagem) {
        super(mensagem);
    }
}
