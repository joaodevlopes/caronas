package br.edu.ifmg.caronas.adaptadores.persistencia;

/**
 * Falha ao ler ou gravar no banco. Não é erro de regra de negócio.
 */
public class ErroDeBancoException extends RuntimeException {

    public ErroDeBancoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
