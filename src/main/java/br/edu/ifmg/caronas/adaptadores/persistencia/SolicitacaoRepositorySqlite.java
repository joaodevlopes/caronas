package br.edu.ifmg.caronas.adaptadores.persistencia;

import br.edu.ifmg.caronas.dominio.Solicitacao;
import br.edu.ifmg.caronas.dominio.SolicitacaoRepository;
import br.edu.ifmg.caronas.dominio.StatusSolicitacao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Guarda as solicitações de vaga no SQLite.
 */
public class SolicitacaoRepositorySqlite implements SolicitacaoRepository {

    private static final String COLUNAS = "id, carona_id, passageiro_id, status";

    private final BancoSqlite banco;

    public SolicitacaoRepositorySqlite(BancoSqlite banco) {
        this.banco = banco;
    }

    @Override
    public void salvar(Solicitacao solicitacao) {
        String sql = "INSERT OR REPLACE INTO solicitacao (" + COLUNAS + ") VALUES (?, ?, ?, ?)";
        try (Connection conexao = banco.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, solicitacao.id());
            comando.setString(2, solicitacao.caronaId());
            comando.setString(3, solicitacao.passageiroId());
            comando.setString(4, solicitacao.status().name());
            comando.executeUpdate();
        } catch (SQLException erro) {
            throw new ErroDeBancoException("Não foi possível salvar a solicitação.", erro);
        }
    }

    @Override
    public Optional<Solicitacao> buscarPorId(String id) {
        return consultar("SELECT " + COLUNAS + " FROM solicitacao WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Solicitacao> listarPorCarona(String caronaId) {
        return consultar("SELECT " + COLUNAS + " FROM solicitacao WHERE carona_id = ?", caronaId);
    }

    private List<Solicitacao> consultar(String sql, String parametro) {
        try (Connection conexao = banco.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, parametro);
            List<Solicitacao> solicitacoes = new ArrayList<>();
            try (ResultSet linhas = comando.executeQuery()) {
                while (linhas.next()) {
                    solicitacoes.add(Solicitacao.restaurar(
                            linhas.getString("id"),
                            linhas.getString("carona_id"),
                            linhas.getString("passageiro_id"),
                            StatusSolicitacao.valueOf(linhas.getString("status"))));
                }
            }
            return solicitacoes;
        } catch (SQLException erro) {
            throw new ErroDeBancoException("Não foi possível consultar as solicitações.", erro);
        }
    }
}
