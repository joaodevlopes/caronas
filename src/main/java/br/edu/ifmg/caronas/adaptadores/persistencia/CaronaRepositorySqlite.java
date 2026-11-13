package br.edu.ifmg.caronas.adaptadores.persistencia;

import br.edu.ifmg.caronas.dominio.Carona;
import br.edu.ifmg.caronas.dominio.CaronaRepository;
import br.edu.ifmg.caronas.dominio.EstadoCarona;
import br.edu.ifmg.caronas.dominio.Rota;
import br.edu.ifmg.caronas.dominio.Vagas;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Guarda as caronas no SQLite. As paradas ficam em uma coluna de texto, separadas por {@value #SEPARADOR}.
 */
public class CaronaRepositorySqlite implements CaronaRepository {

    private static final String SEPARADOR = ";";
    private static final String COLUNAS = "id, motorista_id, paradas, saida, vagas_total, vagas_ocupadas, estado";

    private final BancoSqlite banco;

    public CaronaRepositorySqlite(BancoSqlite banco) {
        this.banco = banco;
    }

    @Override
    public void salvar(Carona carona) {
        String sql = "INSERT OR REPLACE INTO carona (" + COLUNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexao = banco.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, carona.id());
            comando.setString(2, carona.motoristaId());
            comando.setString(3, String.join(SEPARADOR, carona.rota().paradas()));
            comando.setString(4, carona.saida().toString());
            comando.setInt(5, carona.vagas().total());
            comando.setInt(6, carona.vagas().ocupadas());
            comando.setString(7, carona.estado().name());
            comando.executeUpdate();
        } catch (SQLException erro) {
            throw new ErroDeBancoException("Não foi possível salvar a carona.", erro);
        }
    }

    @Override
    public Optional<Carona> buscarPorId(String id) {
        List<Carona> encontradas = consultar("SELECT " + COLUNAS + " FROM carona WHERE id = ?", id);
        return encontradas.stream().findFirst();
    }

    @Override
    public List<Carona> listarTodas() {
        return consultar("SELECT " + COLUNAS + " FROM carona ORDER BY saida");
    }

    private List<Carona> consultar(String sql, String... parametros) {
        try (Connection conexao = banco.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                comando.setString(i + 1, parametros[i]);
            }
            List<Carona> caronas = new ArrayList<>();
            try (ResultSet linhas = comando.executeQuery()) {
                while (linhas.next()) {
                    caronas.add(paraCarona(linhas));
                }
            }
            return caronas;
        } catch (SQLException erro) {
            throw new ErroDeBancoException("Não foi possível consultar as caronas.", erro);
        }
    }

    private Carona paraCarona(ResultSet linha) throws SQLException {
        return Carona.restaurar(
                linha.getString("id"),
                linha.getString("motorista_id"),
                new Rota(Arrays.asList(linha.getString("paradas").split(SEPARADOR))),
                LocalDateTime.parse(linha.getString("saida")),
                new Vagas(linha.getInt("vagas_total"), linha.getInt("vagas_ocupadas")),
                EstadoCarona.valueOf(linha.getString("estado")));
    }
}
