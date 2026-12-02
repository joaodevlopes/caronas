package br.edu.ifmg.caronas.repository;

import br.edu.ifmg.caronas.entity.Aviso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso aos avisos no banco.
 */
public interface AvisoRepository extends JpaRepository<Aviso, String> {

    /**
     * Avisos de um usuário, do mais novo para o mais antigo.
     */
    List<Aviso> findByDestinatarioIdOrderByCriadoEmDesc(String destinatarioId);
}
