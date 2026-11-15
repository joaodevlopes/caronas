package br.edu.ifmg.caronas.entity;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Viagem planejada por um motorista, com vagas oferecidas a passageiros.
 *
 * <p>Além de virar tabela no banco, a entidade guarda as regras que valem para qualquer carona,
 * como "não ocupar vaga se não estiver aberta". As regras de publicação (horário no futuro,
 * origem diferente do destino) ficam no {@code CaronaService}.
 */
@Entity
public class Carona {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String motoristaId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "carona_parada")
    @OrderColumn(name = "ordem")
    @Column(name = "parada")
    private List<String> paradas = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime saida;

    @Embedded
    private Vagas vagas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCarona estado;

    /**
     * Construtor vazio exigido pelo JPA para ler a carona do banco.
     */
    protected Carona() {
    }

    /**
     * Cria uma carona nova, aberta e com todas as vagas livres.
     */
    public Carona(String motoristaId, List<String> paradas, LocalDateTime saida, int totalDeVagas) {
        if (motoristaId == null || motoristaId.isBlank()) {
            throw new RegraVioladaException("A carona precisa de um motorista.");
        }
        if (saida == null) {
            throw new RegraVioladaException("Informe o horário de saída.");
        }
        this.motoristaId = motoristaId;
        this.paradas = new ArrayList<>(new Rota(paradas).paradas());
        this.saida = saida;
        this.vagas = Vagas.novas(totalDeVagas);
        this.estado = EstadoCarona.ABERTA;
    }

    /**
     * Ocupa uma vaga. Se era a última, a carona fica lotada.
     */
    public void ocuparVaga() {
        if (estado != EstadoCarona.ABERTA) {
            throw new RegraVioladaException("A carona está " + estado.getDescricao() + ".");
        }
        vagas = vagas.ocupar();
        if (vagas.cheias()) {
            estado = EstadoCarona.LOTADA;
        }
    }

    /**
     * Devolve uma vaga. Se a carona estava lotada, volta a ficar aberta.
     */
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
     * Diz se a carona serve para um passageiro: está aberta e passa pelos dois pontos na ordem certa.
     */
    public boolean servePara(String origemPassageiro, String destinoPassageiro) {
        return estado == EstadoCarona.ABERTA && getRota().passaPor(origemPassageiro, destinoPassageiro);
    }

    public int vagasLivres() {
        return vagas.livres();
    }

    public Rota getRota() {
        return new Rota(paradas);
    }

    public String getId() {
        return id;
    }

    public String getMotoristaId() {
        return motoristaId;
    }

    public List<String> getParadas() {
        return List.copyOf(paradas);
    }

    public LocalDateTime getSaida() {
        return saida;
    }

    public Vagas getVagas() {
        return vagas;
    }

    public EstadoCarona getEstado() {
        return estado;
    }
}
