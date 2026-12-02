package br.edu.ifmg.caronas.service.evento;

/**
 * Padrão Adapter: a interface que o nosso sistema espera para mandar uma mensagem a um usuário.
 *
 * <p>Serviços de mensagem de fora (e-mail, SMS) têm métodos diferentes deste. Para cada um existe um
 * adaptador que implementa esta interface, como o {@code EmailAdapter}.
 */
public interface Notificador {

    void enviar(String usuarioId, String titulo, String mensagem);
}
