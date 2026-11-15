package br.edu.ifmg.caronas.dominio;

/**
 * Controle de vagas de uma carona. É imutável: ocupar e liberar devolvem um novo objeto.
 */
public record Vagas(int total, int ocupadas) {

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
