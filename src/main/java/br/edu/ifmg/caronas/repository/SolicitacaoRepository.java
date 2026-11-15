package br.edu.ifmg.caronas.repository;

import br.edu.ifmg.caronas.entity.Solicitacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso às solicitações de vaga no banco.
 */
public interface SolicitacaoRepository extends JpaRepository<Solicitacao, String> {

    /**
     * O Spring monta a consulta pelo nome do método: busca as solicitações cuja carona tem esse id.
     */
    List<Solicitacao> findByCaronaId(String caronaId);
}
