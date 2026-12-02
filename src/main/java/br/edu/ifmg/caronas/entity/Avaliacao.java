package br.edu.ifmg.caronas.entity;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Nota que um participante dá a outro depois da viagem.
 *
 * <p>Aqui ficam as regras que dependem só da própria avaliação (nota, comentário, não avaliar a si mesmo).
 * As que dependem da carona e dos pedidos ficam no {@code AvaliacaoService}.
 */
@Entity
public class Avaliacao {

    public static final int NOTA_MINIMA = 1;
    public static final int NOTA_MAXIMA = 5;
    public static final int TAMANHO_MAXIMO_DO_COMENTARIO = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(optional = false)
    private Carona carona;

    @Column(nullable = false)
    private String avaliadorId;

    @Column(nullable = false)
    private String avaliadoId;

    @Column(nullable = false)
    private int nota;

    @Column(length = TAMANHO_MAXIMO_DO_COMENTARIO)
    private String comentario;

    /**
     * Construtor vazio exigido pelo JPA.
     */
    protected Avaliacao() {
    }

    public Avaliacao(Carona carona, String avaliadorId, String avaliadoId, int nota, String comentario) {
        exigirPessoasDiferentes(avaliadorId, avaliadoId);
        exigirNotaValida(nota);
        this.carona = carona;
        this.avaliadorId = avaliadorId;
        this.avaliadoId = avaliadoId;
        this.nota = nota;
        guardarComentario(comentario);
    }

    private static void exigirPessoasDiferentes(String avaliadorId, String avaliadoId) {
        if (avaliadorId != null && avaliadorId.equals(avaliadoId)) {
            throw new RegraVioladaException("Você não pode avaliar a si mesmo.");
        }
    }

    private static void exigirNotaValida(int nota) {
        if (nota < NOTA_MINIMA || nota > NOTA_MAXIMA) {
            throw new RegraVioladaException("A nota deve ser de " + NOTA_MINIMA + " a " + NOTA_MAXIMA + ".");
        }
    }

    /**
     * Comentário é opcional: em branco, o campo fica vazio (null no banco).
     */
    private void guardarComentario(String texto) {
        if (texto == null || texto.isBlank()) {
            return;
        }
        if (texto.length() > TAMANHO_MAXIMO_DO_COMENTARIO) {
            throw new RegraVioladaException(
                    "O comentário pode ter no máximo " + TAMANHO_MAXIMO_DO_COMENTARIO + " caracteres.");
        }
        this.comentario = texto.trim();
    }

    public String getId() {
        return id;
    }

    public Carona getCarona() {
        return carona;
    }

    public String getAvaliadorId() {
        return avaliadorId;
    }

    public String getAvaliadoId() {
        return avaliadoId;
    }

    public int getNota() {
        return nota;
    }

    public String getComentario() {
        return comentario;
    }
}
