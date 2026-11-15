package br.edu.ifmg.caronas.dominio;

import java.time.LocalDateTime;

/**
 * Viagem planejada por um motorista, com vagas oferecidas a passageiros.
 *
 * <p>As regras de publicação (horário no futuro, origem diferente do destino) ficam na ação
 * {@code PublicarCarona}. Aqui ficam só as regras que valem para qualquer carona.
 */
public class Carona {

    private final String id;
    private final String motoristaId;
    private final Rota rota;
    private final LocalDateTime saida;
    private Vagas vagas;
    private EstadoCarona estado;

    private Carona(String id, String motoristaId, Rota rota, LocalDateTime saida, Vagas vagas,
            EstadoCarona estado) {
        if (motoristaId == null || motoristaId.isBlank()) {
            throw new RegraVioladaException("A carona precisa de um motorista.");
        }
        if (rota == null || saida == null || vagas == null || estado == null) {
            throw new RegraVioladaException("Rota, horário de saída e vagas são obrigatórios.");
        }
        this.id = id;
        this.motoristaId = motoristaId;
        this.rota = rota;
        this.saida = saida;
        this.vagas = vagas;
        this.estado = estado;
    }

    /**
     * Cria uma carona nova, aberta e com todas as vagas livres.
     */
    public static Carona nova(String id, String motoristaId, Rota rota, LocalDateTime saida, int totalDeVagas) {
        return new Carona(id, motoristaId, rota, saida, Vagas.novas(totalDeVagas), EstadoCarona.ABERTA);
    }

    /**
     * Recria uma carona já salva, usada pelos repositórios.
     */
    public static Carona restaurar(String id, String motoristaId, Rota rota, LocalDateTime saida, Vagas vagas,
            EstadoCarona estado) {
        return new Carona(id, motoristaId, rota, saida, vagas, estado);
    }

    public void ocuparVaga() {
        if (estado != EstadoCarona.ABERTA) {
            throw new RegraVioladaException("Só é possível ocupar vaga em carona aberta.");
        }
        vagas = vagas.ocupar();
        if (vagas.cheias()) {
            estado = EstadoCarona.LOTADA;
        }
    }

    public void liberarVaga() {
        vagas = vagas.liberar();
        if (estado == EstadoCarona.LOTADA) {
            estado = EstadoCarona.ABERTA;
        }
    }

    public boolean ehMotorista(String usuarioId) {
        return motoristaId.equals(usuarioId);
    }

    /**
     * Diz se a carona serve para um passageiro: passa pelos dois pontos na ordem certa e tem vaga.
     */
    public boolean servePara(String origemPassageiro, String destinoPassageiro) {
        return estado == EstadoCarona.ABERTA && rota.passaPor(origemPassageiro, destinoPassageiro);
    }

    public int vagasLivres() {
        return vagas.livres();
    }

    public String id() {
        return id;
    }

    public String motoristaId() {
        return motoristaId;
    }

    public Rota rota() {
        return rota;
    }

    public LocalDateTime saida() {
        return saida;
    }

    public Vagas vagas() {
        return vagas;
    }

    public EstadoCarona estado() {
        return estado;
    }
}
