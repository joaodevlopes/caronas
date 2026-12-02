package br.edu.ifmg.caronas.repository;

import br.edu.ifmg.caronas.entity.Avaliacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acesso às avaliações no banco.
 */
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, String> {

    List<Avaliacao> findByAvaliadoId(String avaliadoId);

    /**
     * O Spring monta a consulta pelo nome: existe avaliação dessa pessoa para essa outra nessa carona?
     */
    boolean existsByCaronaIdAndAvaliadorIdAndAvaliadoId(String caronaId, String avaliadorId, String avaliadoId);

    /**
     * Média das notas recebidas. Devolve {@code null} se a pessoa ainda não foi avaliada.
     */
    @Query("select avg(a.nota) from Avaliacao a where a.avaliadoId = :avaliadoId")
    Double mediaDoAvaliado(@Param("avaliadoId") String avaliadoId);
}
