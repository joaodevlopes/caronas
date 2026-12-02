package br.edu.ifmg.caronas.entity;

import br.edu.ifmg.caronas.exception.AcessoNegadoException;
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
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Viagem planejada por um motorista, com vagas oferecidas a passageiros.
 *
 * <p>Além de virar tabela no banco, a entidade guarda as regras que valem para qualquer carona.
 * O que pode ser feito em cada momento (ocupar vaga, cancelar, iniciar) é decidido pelo estado atual,
 * com o padrão State: a carona só repassa a ação para {@code estado.regras()}.
 */
@Entity
@SuppressWarnings("PMD.TooManyMethods") // É a raiz do agregado: cada método é uma ação da carona ou um getter.
// Os métodos de estado só repassam para o padrão State, então a complexidade de cada um é 1.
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
     * Trava otimista: se duas pessoas mudam a mesma carona ao mesmo tempo (dois motoristas aprovando
     * a última vaga em duas abas), a segunda gravação é recusada em vez de passar do número de vagas.
     */
    @Version
    private Long versao;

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
        estado.regras().ocuparVaga(this);
    }

    /**
     * Devolve uma vaga. Se a carona estava lotada, volta a ficar aberta.
     */
    public void liberarVaga() {
        estado.regras().liberarVaga(this);
    }

    /**
     * Motorista cancela a carona. Só vale antes da viagem começar.
     */
    public void cancelar(String usuarioId) {
        exigirMotorista(usuarioId, "cancelar a carona");
        estado.regras().cancelar(this);
    }

    /**
     * Motorista começa a viagem. Depois disso ninguém entra nem sai.
     */
    public void iniciar(String usuarioId) {
        exigirMotorista(usuarioId, "iniciar a viagem");
        estado.regras().iniciar(this);
    }

    /**
     * Motorista termina a viagem.
     */
    public void concluir(String usuarioId) {
        exigirMotorista(usuarioId, "concluir a viagem");
        estado.regras().concluir(this);
    }

    /**
     * Diz se passageiros podem pedir vaga agora.
     */
    public boolean aceitaPedidos() {
        return estado.regras().aceitaPedidos();
    }

    /**
     * Diz se os participantes podem se avaliar agora (só depois da viagem).
     */
    public boolean aceitaAvaliacoes() {
        return estado.regras().aceitaAvaliacoes();
    }

    /**
     * Texto curto para avisos, como "Neves para Centro, 20/11 às 07:00".
     */
    public String resumo() {
        Rota rota = getRota();
        return rota.origem() + " para " + rota.destino() + ", "
                + saida.format(DateTimeFormatter.ofPattern("dd/MM 'às' HH:mm"));
    }

    // ---------- usados só pelos estados (padrão State) ----------

    void ocuparUmaVaga() {
        vagas = vagas.ocupar();
    }

    void liberarUmaVaga() {
        vagas = vagas.liberar();
    }

    boolean vagasCheias() {
        return vagas.cheias();
    }

    void mudarPara(EstadoCarona novoEstado) {
        estado = novoEstado;
    }

    private void exigirMotorista(String usuarioId, String acao) {
        if (!ehMotorista(usuarioId)) {
            throw new AcessoNegadoException("Só o motorista da carona pode " + acao + ".");
        }
    }

    public boolean ehMotorista(String usuarioId) {
        return motoristaId.equals(usuarioId);
    }

    /**
     * Diz se a carona serve para um passageiro: está aberta e passa pelos dois pontos na ordem certa.
     */
    public boolean servePara(String origemPassageiro, String destinoPassageiro) {
        return aceitaPedidos() && getRota().passaPor(origemPassageiro, destinoPassageiro);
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
