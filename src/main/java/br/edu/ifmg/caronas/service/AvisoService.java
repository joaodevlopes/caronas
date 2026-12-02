package br.edu.ifmg.caronas.service;

import br.edu.ifmg.caronas.entity.Aviso;
import br.edu.ifmg.caronas.repository.AvisoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consulta os avisos de um usuário. Quem cria os avisos é o ouvinte {@code CaixaDeAvisos}.
 */
@Service
public class AvisoService {

    private final AvisoRepository avisos;

    public AvisoService(AvisoRepository avisos) {
        this.avisos = avisos;
    }

    @Transactional(readOnly = true)
    public List<Aviso> listarDoUsuario(String usuarioId) {
        return avisos.findByDestinatarioIdOrderByCriadoEmDesc(usuarioId);
    }
}
