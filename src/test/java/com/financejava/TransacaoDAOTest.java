package com.financejava;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TransacaoDAOTest {

    // Diretório temporário criado pelo JUnit.
    @TempDir
    Path pastaTemporaria;

    private String urlAnterior;

    // Prepara um banco isolado antes de cada teste.
    @BeforeEach
    void prepararBanco() {

        urlAnterior = System.getProperty("financejava.db.url");

        Path banco = pastaTemporaria.resolve("teste.db");

        System.setProperty(
                "financejava.db.url",
                "jdbc:sqlite:" + banco.toAbsolutePath()
        );

        ConexaoSQLite.criarTabela();
    }

    // Restaura a configuração após cada teste.
    @AfterEach
    void restaurarConfiguracao() {

        if (urlAnterior == null) {
            System.clearProperty("financejava.db.url");
        } else {
            System.setProperty(
                    "financejava.db.url", urlAnterior);
        }
    }

    // Testa a conexão com o banco temporário.
    @Test
    void deveConectarAoBanco() throws Exception {

        try (Connection conexao = ConexaoSQLite.conectar()) {

            assertNotNull(conexao);
            assertFalse(conexao.isClosed());

            assertEquals(
                    System.getProperty("financejava.db.url"),
                    conexao.getMetaData().getURL()
            );
        }
    }

    @Test
    void deveInserirReceita() {

        Transacao receita = new Transacao(
                "Salário",
                new BigDecimal("5000.00"),
                "Receita"
        );

        TransacaoDAO.inserir(receita);

        BigDecimal saldo = TransacaoDAO.calcularSaldo();

        assertNotNull(saldo);
        assertEquals(0, saldo.compareTo(
                new BigDecimal("5000.00")));
    }

    @Test
    void deveInserirDespesa() {

        Transacao despesa = new Transacao(
                "Supermercado",
                new BigDecimal("350.00"),
                "Despesa"
        );

        TransacaoDAO.inserir(despesa);

        BigDecimal saldo = TransacaoDAO.calcularSaldo();

        assertNotNull(saldo);
        assertEquals(0, saldo.compareTo(
                new BigDecimal("-350.00")));
    }

    @Test
    void deveCalcularSaldo() {

        TransacaoDAO.inserir(new Transacao(
                "Salário",
                new BigDecimal("5000.00"),
                "Receita"
        ));

        TransacaoDAO.inserir(new Transacao(
                "Aluguel",
                new BigDecimal("1500.00"),
                "Despesa"
        ));

        BigDecimal saldo = TransacaoDAO.calcularSaldo();

        assertNotNull(saldo);
        assertEquals(0, saldo.compareTo(
                new BigDecimal("3500.00")));
    }

    @Test
    void deveAtualizarValor() {

        TransacaoDAO.inserir(new Transacao(
                "Salário",
                new BigDecimal("5000.00"),
                "Receita"
        ));

        TransacaoDAO.atualizarValor(
                1, new BigDecimal("6000.00"));

        BigDecimal saldo = TransacaoDAO.calcularSaldo();

        assertNotNull(saldo);
        assertEquals(0, saldo.compareTo(
                new BigDecimal("6000.00")));
    }

    @Test
    void deveAtualizarDescricao() throws Exception {

        TransacaoDAO.inserir(new Transacao(
                "Salário",
                new BigDecimal("5000.00"),
                "Receita"
        ));

        TransacaoDAO.atualizarDescricao(
                1, "Salário mensal");

        String sql = "SELECT descricao FROM transacoes WHERE id = ?";

        try (Connection conexao = ConexaoSQLite.conectar(); PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, 1);

            try (ResultSet resultado = comando.executeQuery()) {

                assertTrue(resultado.next());

                assertEquals(
                        "Salário mensal",
                        resultado.getString("descricao")
                );
            }
        }
    }

    @Test
    void deveExcluirTransacao() throws Exception {

        TransacaoDAO.inserir(new Transacao(
                "Salário",
                new BigDecimal("5000.00"),
                "Receita"
        ));

        TransacaoDAO.excluirPorId(1);

        String sql = "SELECT COUNT(*) FROM transacoes";

        try (Connection conexao = ConexaoSQLite.conectar(); PreparedStatement comando = conexao.prepareStatement(sql); ResultSet resultado = comando.executeQuery()) {

            assertTrue(resultado.next());
            assertEquals(0, resultado.getInt(1));
        }
    }

    @Test
    void deveAtualizarTransacaoCompleta() throws SQLException {

        // Cadastra uma transação inicial.
        Transacao original = new Transacao(
                "Salario",
                new BigDecimal("5000.00"),
                "Receita"
        );

        TransacaoDAO.inserir(original);

        // Cria os novos dados da transação.
        Transacao atualizada = new Transacao(
                "Pagamento",
                new BigDecimal("1500.00"),
                "Despesa"
        );

        // Executa a atualização.
        int resultado = TransacaoDAO.atualizar(1, atualizada);

        // Verifica se um registro foi atualizado.
        assertEquals(1, resultado);

        // Recupera a transação do banco.
        TransacaoDTO registro = TransacaoDAO.listarTodas().get(0);

        // Verifica os atributos atualizados.
        assertEquals("Pagamento", registro.descricao());

        assertEquals(
                new BigDecimal("1500.00"),
                registro.valor()
        );

        assertEquals("Despesa", registro.tipo());

        assertEquals(1, registro.id());
    }
}
