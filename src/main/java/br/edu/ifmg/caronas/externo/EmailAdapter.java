package br.edu.ifmg.caronas.externo;

import br.edu.ifmg.caronas.service.evento.Notificador;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

/**
 * Padrão Adapter: faz o {@link ServicoDeEmailSimulado} funcionar como um {@link Notificador}.
 *
 * <p>Traduz o que o sistema tem (id do usuário, título, texto) para o que o serviço pede (endereço, assunto,
 * HTML), e traduz o código de resposta do serviço para exceção. Se o serviço de e-mail for trocado, só
 * esta classe muda.
 */
@Component
public class EmailAdapter implements Notificador {

    /** Sem cadastro de usuários, o endereço é montado a partir do id. */
    static final String DOMINIO = "@caronas.ifmg.edu.br";

    private final ServicoDeEmailSimulado servico;

    public EmailAdapter(ServicoDeEmailSimulado servico) {
        this.servico = servico;
    }

    @Override
    public void enviar(String usuarioId, String titulo, String mensagem) {
        String endereco = usuarioId + DOMINIO;
        String corpo = "<p>" + HtmlUtils.htmlEscape(mensagem) + "</p>";
        int codigo = servico.enviarEmail(endereco, "[Caronas] " + titulo, corpo);
        if (codigo != ServicoDeEmailSimulado.ENVIADO) {
            throw new IllegalStateException("O serviço de e-mail recusou a mensagem para " + endereco
                    + " (código " + codigo + ").");
        }
    }
}
