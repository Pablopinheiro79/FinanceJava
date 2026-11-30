package com.financejava;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoSQLite {

    private static final String URL_PADRAO
            = "jdbc:sqlite:financejava.db";

    public static Connection conectar() throws SQLException {

        // Permite configurar um banco exclusivo para testes.
        String url = System.getProperty(
                "financejava.db.url", URL_PADRAO);

        return DriverManager.getConnection(url);
    }

    public static void criarTabela() {

        String sql = """
        CREATE TABLE IF NOT EXISTS transacoes (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            descricao TEXT NOT NULL,
            valor TEXT NOT NULL,
            tipo TEXT NOT NULL
        );
        """;

        try (Connection conexao = conectar(); Statement comando = conexao.createStatement()) {

            comando.executeUpdate(sql);

            System.out.println("Tabela criada com sucesso!");

        } catch (SQLException e) {
            System.out.println(
                    "Erro ao criar tabela: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        try (Connection conexao = conectar()) {

            System.out.println(
                    "Conexão com SQLite realizada com sucesso!"
            );

            // Cria a tabela de transações.
            criarTabela();

        } catch (SQLException e) {

            System.out.println(
                    "Erro na conexão: " + e.getMessage()
            );
        }
    }

}
