package br.edu.ifmg.caronas.externo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Simula a biblioteca de um serviço de e-mail de terceiros. Não envia nada: só escreve no log.
 *
 * <p>A interface dela é diferente da nossa, de propósito, como seria numa biblioteca real: pede endereço
 * de e-mail em vez de id do usuário, corpo em HTML e responde com um código numérico em vez de exceção.
 * Por isso o sistema não a usa direto, e sim pelo {@link EmailAdapter}.
 */
@Component
public class ServicoDeEmailSimulado {

    /** Código que o serviço devolve quando aceita a mensagem. */
    public static final int ENVIADO = 250;

    /** Código que o serviço devolve quando o endereço é inválido. */
    public static final int ENDERECO_INVALIDO = 550;

    private static final Logger LOG = LoggerFactory.getLogger(ServicoDeEmailSimulado.class);

    public int enviarEmail(String enderecoDeEmail, String assunto, String corpoHtml) {
        if (enderecoDeEmail == null || !enderecoDeEmail.contains("@")) {
            return ENDERECO_INVALIDO;
        }
        LOG.info("[e-mail simulado] para {} | {} | {}", enderecoDeEmail, assunto, corpoHtml);
        return ENVIADO;
    }
}
