package br.edu.ifmg.caronas.service.evento;

/**
 * O que aconteceu no sistema e merece aviso. O título aparece no aviso e no assunto do e-mail.
 */
public enum TipoDeEvento {
    PEDIDO_RECEBIDO("Novo pedido de vaga"),
    PEDIDO_APROVADO("Pedido aprovado"),
    PEDIDO_RECUSADO("Pedido recusado"),
    PEDIDO_CANCELADO("Passageiro desistiu"),
    CARONA_CANCELADA("Carona cancelada"),
    AVALIACAO_RECEBIDA("Você foi avaliado");

    private final String titulo;

    TipoDeEvento(String titulo) {
        this.titulo = titulo;
    }

    public String getTitulo() {
        return titulo;
    }
}
