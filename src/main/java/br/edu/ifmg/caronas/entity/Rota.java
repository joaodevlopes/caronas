package br.edu.ifmg.caronas.entity;

import br.edu.ifmg.caronas.exception.RegraVioladaException;
import java.util.List;
import java.util.Locale;

/**
 * Paradas da carona em ordem: a primeira é a origem e a última é o destino.
 *
 * <p>Não é tabela no banco. As paradas ficam salvas dentro da carona, e a Rota só guarda a regra de ordem.
 */
public record Rota(List<String> paradas) {

    public Rota {
        if (paradas == null || paradas.size() < 2) {
            throw new RegraVioladaException("A rota precisa de pelo menos origem e destino.");
        }
        if (paradas.stream().anyMatch(parada -> parada == null || parada.isBlank())) {
            throw new RegraVioladaException("A rota não pode ter parada em branco.");
        }
        long distintas = paradas.stream().map(Rota::normalizar).distinct().count();
        if (distintas < paradas.size()) {
            throw new RegraVioladaException("A rota não pode passar duas vezes pela mesma parada.");
        }
        paradas = List.copyOf(paradas);
    }

    public String origem() {
        return paradas.getFirst();
    }

    public String destino() {
        return paradas.getLast();
    }

    /**
     * Diz se a rota passa pela origem do passageiro e, depois, pelo destino dele.
     */
    public boolean passaPor(String origemPassageiro, String destinoPassageiro) {
        int posicaoOrigem = posicaoDe(origemPassageiro);
        int posicaoDestino = posicaoDe(destinoPassageiro);
        return posicaoOrigem >= 0 && posicaoDestino > posicaoOrigem;
    }

    private int posicaoDe(String local) {
        if (local == null) {
            return -1;
        }
        String procurado = normalizar(local);
        for (int i = 0; i < paradas.size(); i++) {
            if (normalizar(paradas.get(i)).equals(procurado)) {
                return i;
            }
        }
        return -1;
    }

    private static String normalizar(String texto) {
        return texto.trim().toLowerCase(Locale.ROOT);
    }
}
