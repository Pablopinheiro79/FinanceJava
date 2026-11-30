package com.financejava;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Centraliza as operações de cadastro, consulta, edição e exclusão no SQLite.
public class TransacaoDAO {

    public static void inserir(Transacao transacao) {

        String sql = """
            INSERT INTO transacoes (descricao, valor, tipo)
            VALUES (?, ?, ?)
            """;

        try (Connection conexao = ConexaoSQLite.conectar(); PreparedStatement comando
                = conexao.prepareStatement(sql)) {

            comando.setString(1, transacao.getDescricao());
            // A coluna valor armazena a representação decimal do BigDecimal como texto.
            comando.setString(2, transacao.getValor().toPlainString());
            comando.setString(3, transacao.getTipo());

            comando.executeUpdate();

            System.out.println("Transação salva no SQLite!");

        } catch (SQLException e) {
            System.out.println(
                    "Erro ao inserir transação: " + e.getMessage()
            );
        }
    }

    // Demonstra a atualização da descrição do ID 1 no banco configurado.
    public static void main(String[] args) {

        System.out.println("=== ANTES DA ALTERAÇÃO ===");
        listar();

        atualizarDescricao(1, "Salário mensal");

        System.out.println("=== DEPOIS DA ALTERAÇÃO ===");
        listar();
    }

    // Exibe os registros no terminal em ordem de ID.
    public static void listar() {

        String sql = """
        SELECT id, descricao, valor, tipo
        FROM transacoes
        ORDER BY id
        """;

        try (Connection conexao = ConexaoSQLite.conectar(); Statement comando = conexao.createStatement(); ResultSet resultados = comando.executeQuery(sql)) {

            System.out.println("=== TRANSAÇÕES DO SQLITE ===");

            while (resultados.next()) {

                int id = resultados.getInt("id");
                String descricao = resultados.getString("descricao");
                String valor = resultados.getString("valor");
                String tipo = resultados.getString("tipo");

                System.out.println(
                        id + " - " + descricao
                        + " | R$ " + valor
                        + " | " + tipo
                );
            }

        } catch (SQLException e) {
            System.out.println(
                    "Erro ao consultar transações: " + e.getMessage()
            );
        }
    }

    public static void excluirPorId(int id) {

        String sql = "DELETE FROM transacoes WHERE id = ?";

        try (Connection conexao = ConexaoSQLite.conectar(); PreparedStatement comando
                = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            int linhasAfetadas = comando.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Transação excluída com sucesso!");
            } else {
                System.out.println("Transação não encontrada.");
            }

        } catch (SQLException e) {
            System.out.println(
                    "Erro ao excluir transação: " + e.getMessage()
            );
        }
    }

    public static void atualizarValor(int id, BigDecimal novoValor) {

        if (novoValor == null
                || novoValor.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Valor inválido.");
            return;
        }

        String sql = "UPDATE transacoes SET valor = ? WHERE id = ?";

        try (Connection conexao = ConexaoSQLite.conectar(); PreparedStatement comando
                = conexao.prepareStatement(sql)) {

            comando.setString(1, novoValor.toPlainString());
            comando.setInt(2, id);

            int linhasAfetadas = comando.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Valor atualizado com sucesso!");
            } else {
                System.out.println("Transação não encontrada.");
            }

        } catch (SQLException e) {
            System.out.println(
                    "Erro ao atualizar transação: " + e.getMessage()
            );
        }
    }

    public static void atualizarDescricao(int id, String novaDescricao) {

        if (novaDescricao == null || novaDescricao.trim().isEmpty()) {
            System.out.println("Descrição inválida.");
            return;
        }

        String sql = "UPDATE transacoes SET descricao = ? WHERE id = ?";

        try (Connection conexao = ConexaoSQLite.conectar(); PreparedStatement comando
                = conexao.prepareStatement(sql)) {

            comando.setString(1, novaDescricao);
            comando.setInt(2, id);

            int linhasAfetadas = comando.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Descrição atualizada com sucesso!");
            } else {
                System.out.println("Transação não encontrada.");
            }

        } catch (SQLException e) {
            System.out.println(
                    "Erro ao atualizar descrição: " + e.getMessage()
            );
        }
    }

    // Soma receitas e subtrai despesas com BigDecimal. Retorna null em caso de erro na consulta ou nos dados.
    public static BigDecimal calcularSaldo() {

        String sql = "SELECT valor, tipo FROM transacoes";
        BigDecimal saldo = BigDecimal.ZERO;

        try (Connection conexao = ConexaoSQLite.conectar(); PreparedStatement comando = conexao.prepareStatement(sql); ResultSet resultados = comando.executeQuery()) {

            while (resultados.next()) {

                BigDecimal valor = new BigDecimal(
                        resultados.getString("valor")
                );

                String tipo = resultados.getString("tipo");

                if ("Receita".equalsIgnoreCase(tipo)) {
                    saldo = saldo.add(valor);

                } else if ("Despesa".equalsIgnoreCase(tipo)) {
                    saldo = saldo.subtract(valor);

                } else {
                    throw new IllegalArgumentException(
                            "Tipo de transação inválido: " + tipo
                    );
                }
            }

            return saldo;

        } catch (SQLException | IllegalArgumentException e) {

            System.out.println(
                    "Erro ao calcular saldo: " + e.getMessage()
            );

            return null;
        }
    }

    // Recupera todas as transações do banco de dados.

public static List<TransacaoDTO> listarTodas()
        throws SQLException {

    List<TransacaoDTO> transacoes = new ArrayList<>();

    String sql = """
        SELECT id, descricao, valor, tipo
        FROM transacoes
        ORDER BY id
        """;

    try (
        Connection conexao = ConexaoSQLite.conectar();
        PreparedStatement comando = conexao.prepareStatement(sql);
        ResultSet resultado = comando.executeQuery()
    ) {

        while (resultado.next()) {

            TransacaoDTO transacao = new TransacaoDTO(
                resultado.getInt("id"),
                resultado.getString("descricao"),
                new BigDecimal(resultado.getString("valor")),
                resultado.getString("tipo")
            );

            transacoes.add(transacao);

        }

    }

    return transacoes;
}


}
