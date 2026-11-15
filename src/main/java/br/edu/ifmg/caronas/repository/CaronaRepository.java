package br.edu.ifmg.caronas.repository;

import br.edu.ifmg.caronas.entity.Carona;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso às caronas no banco. O Spring Data JPA gera o SQL de save, findById e findAll sozinho.
 */
public interface CaronaRepository extends JpaRepository<Carona, String> {
}
