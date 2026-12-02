package com.financejava;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Scanner;

public class Main {

    // Exibe as operações disponíveis no terminal.
    public static void exibirMenu() {

        System.out.println("====== FINANCEJAVA 2.0 ======");
        System.out.println("1 - Cadastrar receita");
        System.out.println("2 - Cadastrar despesa");
        System.out.println("3 - Listar transações");
        System.out.println("4 - Consultar saldo");
        System.out.println("5 - Excluir transação");
        System.out.println("6 - Editar transação");
        System.out.println("0 - Sair");
    }

    // Valida a descrição e o valor antes de encaminhar a receita ou despesa ao DAO.
    public static void cadastrarTransacaoSQLite(
            Scanner scanner, String tipo) {

        System.out.println("=== CADASTRAR "
                + tipo.toUpperCase(Locale.ROOT) + " ===");

        System.out.print("Descrição: ");
        String descricao = scanner.nextLine();

        if (descricao.trim().isEmpty()) {
            System.out.println("Descrição inválida.");
            return;
        }

        System.out.print("Valor: ");

        BigDecimal valor;

        try {
            String entrada = scanner.nextLine();
            // Aceita vírgula como separador decimal na entrada.
            entrada = entrada.replace(",", ".");
            valor = new BigDecimal(entrada);

        } catch (NumberFormatException e) {
            System.out.println("Valor numérico inválido.");
            return;
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("O valor deve ser maior que zero.");
            return;
        }

        Transacao novaTransacao
                = new Transacao(descricao, valor, tipo);

        TransacaoDAO.inserir(novaTransacao);
    }

    // Lista as transações e solicita o ID e a confirmação para excluir um registro.
    public static void excluirTransacaoSQLite(Scanner scanner) {

        System.out.println("=== EXCLUIR TRANSAÇÃO ===");

        TransacaoDAO.listar();

        System.out.print("Digite o ID da transação: ");

        int id;

        try {
            id = Integer.parseInt(scanner.nextLine());

        } catch (NumberFormatException e) {
            System.out.println("ID inválido.");
            return;
        }

        if (id <= 0) {
            System.out.println("O ID deve ser maior que zero.");
            return;
        }

        System.out.print("Confirma a exclusão? (S/N): ");

        String confirmacao = scanner.nextLine();

        if (confirmacao.equalsIgnoreCase("S")) {

            int resultado = TransacaoDAO.excluirPorId(id);

            if (resultado > 0) {

                System.out.println("Transação excluída com sucesso!");

            } else if (resultado == 0) {

                System.out.println("Transação não encontrada.");

            } else {

                System.out.println("Erro ao excluir transação.");

            }

        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    // Valida o novo valor ou a nova descrição antes de atualizar o registro pelo ID.
    public static void editarTransacaoSQLite(Scanner scanner) {

        System.out.println("=== EDITAR TRANSAÇÃO ===");

        TransacaoDAO.listar();

        System.out.print("Digite o ID da transação: ");

        int id;

        try {
            id = Integer.parseInt(scanner.nextLine());

        } catch (NumberFormatException e) {
            System.out.println("ID inválido.");
            return;
        }

        if (id <= 0) {
            System.out.println("ID inválido.");
            return;
        }

        System.out.println("1 - Alterar valor");
        System.out.println("2 - Alterar descrição");
        System.out.print("Escolha uma opção: ");

        String opcao = scanner.nextLine();

        if (opcao.equals("1")) {

            System.out.print("Digite o novo valor: ");

            try {
                String entrada = scanner.nextLine();
                entrada = entrada.replace(",", ".");

                BigDecimal novoValor = new BigDecimal(entrada);

                if (novoValor.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Valor inválido.");
                    return;
                }

                TransacaoDAO.atualizarValor(id, novoValor);

            } catch (NumberFormatException e) {
                System.out.println("Valor numérico inválido.");
            }

        } else if (opcao.equals("2")) {

            System.out.print("Digite a nova descrição: ");

            String novaDescricao = scanner.nextLine();

            if (novaDescricao.trim().isEmpty()) {
                System.out.println("Descrição inválida.");
                return;
            }

            TransacaoDAO.atualizarDescricao(id, novaDescricao);

        } else {
            System.out.println("Opção inválida.");
        }
    }

    // Inicializa a tabela de transações e executa o menu de operações no SQLite.
    public static void main(String[] args) {

        System.out.println("--------------------------------");
        System.out.println("Bem-vindo ao FinanceJava!");
        System.out.println("Sistema de Controle de Finanças Pessoais de Pablo");
        System.out.println("Desenvolvido em Java com POO");
        System.out.println("--------------------------------");

        ConexaoSQLite.criarTabela();

        // Configura a apresentação monetária em reais.
        NumberFormat moeda = NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("pt-BR"));

        Scanner scanner = new Scanner(System.in);

        int opcao = -1;

        // Mantém o programa em execução até a opção 0.
        while (opcao != 0) {

            exibirMenu();

            System.out.print("Escolha uma opção: ");

            try {
                opcao = scanner.nextInt();
                scanner.nextLine();

            } catch (java.util.InputMismatchException e) {

                System.out.println("ERRO! Digite apenas números.");
                scanner.nextLine();
                continue;
            }

            switch (opcao) {

                case 1:
                    cadastrarTransacaoSQLite(scanner, "Receita");
                    break;

                case 2:
                    cadastrarTransacaoSQLite(scanner, "Despesa");
                    break;

                case 3:
                    System.out.println("LISTA DE TRANSAÇÕES:");
                    TransacaoDAO.listar();
                    break;

                case 4:

                    BigDecimal saldo = TransacaoDAO.calcularSaldo();

                    if (saldo != null) {

                        System.out.println("SALDO DA CONTA:");
                        System.out.println(moeda.format(saldo));

                    } else {

                        System.out.println(
                                "Não foi possível consultar o saldo.");
                    }

                    break;

                case 5:
                    excluirTransacaoSQLite(scanner);
                    break;

                case 6:
                    editarTransacaoSQLite(scanner);
                    break;

                case 0:
                    System.out.println("Encerrando FinanceJava...");
                    break;

                default:
                    System.out.println("Opção inválida!");
            }
        }

        scanner.close();
    }
}
