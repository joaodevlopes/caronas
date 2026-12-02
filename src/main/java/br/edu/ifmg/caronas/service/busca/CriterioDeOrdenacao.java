package br.edu.ifmg.caronas.service.busca;

import br.edu.ifmg.caronas.entity.Carona;
import java.util.Comparator;

/**
 * Padrão Strategy: uma forma de ordenar o resultado da busca.
 *
 * <p>Cada critério é uma classe com {@code @Component}. O {@code BuscaService} recebe todos do Spring e
 * escolhe pelo {@link #nome()} que veio no parâmetro {@code ordenarPor}. Para criar um critério novo,
 * basta uma classe nova que implemente esta interface: o service e o controller não mudam.
 */
public interface CriterioDeOrdenacao {

    /**
     * Valor aceito no parâmetro {@code ordenarPor}, como "horario".
     */
    String nome();

    /**
     * Como comparar duas caronas: a que vem primeiro aparece antes no resultado.
     */
    Comparator<Carona> comparador();
}
