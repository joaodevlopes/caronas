package br.edu.ifmg.caronas.entity;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Controle de vagas de uma carona: total e quantas estão ocupadas.
 *
 * <p>É imutável: ocupar e liberar devolvem um novo objeto. No banco, as duas colunas ficam
 * dentro da tabela da carona ({@code @Embeddable}).
 */
@Embeddable
public record Vagas(
        @Column(name = "vagas_total") int total,
        @Column(name = "vagas_ocupadas") int ocupadas) {

    public Vagas {
        if (total < 1) {
            throw new RegraVioladaException("A carona precisa ter pelo menos 1 vaga.");
        }
        if (ocupadas < 0 || ocupadas > total) {
            throw new RegraVioladaException("Número de vagas ocupadas inválido.");
        }
    }

    public static Vagas novas(int total) {
        return new Vagas(total, 0);
    }

    public int livres() {
        return total - ocupadas;
    }

    public boolean cheias() {
        return ocupadas == total;
    }

    public Vagas ocupar() {
        if (cheias()) {
            throw new RegraVioladaException("A carona não tem vaga livre.");
        }
        return new Vagas(total, ocupadas + 1);
    }

    public Vagas liberar() {
        if (ocupadas == 0) {
            throw new RegraVioladaException("Não há vaga ocupada para liberar.");
        }
        return new Vagas(total, ocupadas - 1);
    }
}
