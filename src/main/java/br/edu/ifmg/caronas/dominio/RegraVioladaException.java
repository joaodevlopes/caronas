package br.edu.ifmg.caronas.dominio;

/**
 * Lançada quando uma regra de negócio é quebrada, como pedir vaga em carona lotada.
 */
public class RegraVioladaException extends RuntimeException {

    public RegraVioladaException(String mensagem) {
        super(mensagem);
    }
}
