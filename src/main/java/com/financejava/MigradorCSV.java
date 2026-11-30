package com.financejava;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MigradorCSV {

    // Exibe os registros do CSV e a contagem no terminal usando uma conta em memória.
    public static void visualizarDadosCSV() {

        Path arquivo = Path.of("transacoes.csv");

        if (!Files.isRegularFile(arquivo)) {
            System.out.println("Arquivo CSV não encontrado.");
            return;
        }

        Conta contaTemporaria = new Conta();

        boolean sucesso
                = ArquivoTransacoes.carregarTransacoes(contaTemporaria);

        if (!sucesso) {
            System.out.println("Migração interrompida: erro no CSV.");
            return;
        }

        System.out.println("=== DADOS PARA MIGRAÇÃO ===");

        contaTemporaria.listarTransacoes();

        System.out.println(
                "Total de registros: "
                + contaTemporaria.getQuantidadeTransacoes()
        );
    }

    // Executa a importação quando o migrador é iniciado diretamente.
    public static void main(String[] args) {

        System.out.println("=== MIGRAÇÃO CSV PARA SQLITE ===");

        importarCSV();

    }

    private static void criarControleMigracao(
            Connection conexao) throws SQLException {

        String sql = """
        CREATE TABLE IF NOT EXISTS migracoes (
            nome TEXT PRIMARY KEY,
            executada_em TEXT DEFAULT CURRENT_TIMESTAMP
        )
        """;

        try (Statement comando = conexao.createStatement()) {
            comando.executeUpdate(sql);
        }
    }

    private static boolean migracaoJaExecutada(
            Connection conexao, String nome) throws SQLException {

        String sql = "SELECT 1 FROM migracoes WHERE nome = ?";

        try (PreparedStatement comando
                = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);

            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        }
    }

    // Importa um CSV válido com registros para a tabela transacoes já criada no SQLite.
    public static void importarCSV() {

        Path arquivo = Path.of("transacoes.csv");

        if (!Files.isRegularFile(arquivo)) {
            System.out.println("CSV não encontrado. Migração cancelada.");
            return;
        }

        Conta origem = new Conta();

        if (!ArquivoTransacoes.carregarTransacoes(origem)) {
            System.out.println("Erro no CSV. Migração cancelada.");
            return;
        }

        if (origem.getQuantidadeTransacoes() == 0) {
            System.out.println("CSV vazio. Migração cancelada.");
            return;
        }

        String nomeMigracao = "csv-para-sqlite-v1";

        try (Connection conexao = ConexaoSQLite.conectar()) {

            criarControleMigracao(conexao);
            // Confirma os registros importados e o controle de migração na mesma transação.
            conexao.setAutoCommit(false);

            try {
                // O nome da migração permite detectar uma importação já concluída.
                if (migracaoJaExecutada(conexao, nomeMigracao)) {
                    conexao.rollback();
                    System.out.println("Esta migração já foi executada.");
                    return;
                }

                String sql = """
                INSERT INTO transacoes (descricao, valor, tipo)
                VALUES (?, ?, ?)
                """;

                try (PreparedStatement comando
                        = conexao.prepareStatement(sql)) {

                    for (Transacao t : origem.getTransacoes()) {
                        comando.setString(1, t.getDescricao());
                        comando.setString(2, t.getValor().toPlainString());
                        comando.setString(3, t.getTipo());
                        comando.addBatch();
                    }

                    comando.executeBatch();
                }

                String sqlRegistro
                        = "INSERT INTO migracoes (nome) VALUES (?)";

                try (PreparedStatement comando
                        = conexao.prepareStatement(sqlRegistro)) {

                    comando.setString(1, nomeMigracao);
                    comando.executeUpdate();
                }

                conexao.commit();

                System.out.println("Migração concluída com sucesso!");

            } catch (SQLException | RuntimeException e) {

                try {
                    conexao.rollback();
                } catch (SQLException erroRollback) {
                    System.out.println(
                            "Erro ao desfazer: " + erroRollback.getMessage()
                    );
                }

                System.out.println(
                        "Migração não concluída: " + e.getMessage()
                );
            }

        } catch (SQLException e) {
            System.out.println(
                    "Erro na conexão: " + e.getMessage()
            );
        }
    }

}
