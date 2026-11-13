package br.edu.ifmg.caronas.adaptadores.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Abre conexões com o arquivo SQLite e cria as tabelas na primeira execução.
 */
public class BancoSqlite {

    private final String url;

    public BancoSqlite(String arquivo) {
        this.url = "jdbc:sqlite:" + arquivo;
        criarTabelas();
    }

    Connection conectar() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void criarTabelas() {
        try (Connection conexao = conectar(); Statement comando = conexao.createStatement()) {
            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS carona (
                        id TEXT PRIMARY KEY,
                        motorista_id TEXT NOT NULL,
                        paradas TEXT NOT NULL,
                        saida TEXT NOT NULL,
                        vagas_total INTEGER NOT NULL,
                        vagas_ocupadas INTEGER NOT NULL,
                        estado TEXT NOT NULL
                    )""");
            comando.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS solicitacao (
                        id TEXT PRIMARY KEY,
                        carona_id TEXT NOT NULL,
                        passageiro_id TEXT NOT NULL,
                        status TEXT NOT NULL
                    )""");
        } catch (SQLException erro) {
            throw new ErroDeBancoException("Não foi possível criar as tabelas.", erro);
        }
    }
}
