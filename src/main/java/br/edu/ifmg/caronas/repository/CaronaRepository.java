package br.edu.ifmg.caronas.repository;

import br.edu.ifmg.caronas.entity.Carona;
import br.edu.ifmg.caronas.entity.EstadoCarona;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso às caronas no banco. O Spring Data JPA gera o SQL de save, findById e findAll sozinho.
 */
public interface CaronaRepository extends JpaRepository<Carona, String> {

    /**
     * O Spring monta a consulta pelo nome do método: caronas que estão nesse estado.
     */
    List<Carona> findByEstado(EstadoCarona estado);
}
