package br.edu.ifmg.caronas.dominio;

import java.util.List;
import java.util.Optional;

/**
 * Onde as caronas ficam salvas. O domínio só conhece esta interface; o banco fica em adaptadores.
 */
public interface CaronaRepository {

    void salvar(Carona carona);

    Optional<Carona> buscarPorId(String id);

    List<Carona> listarTodas();
}
