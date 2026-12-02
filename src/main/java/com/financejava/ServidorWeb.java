package com.financejava;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpServer;

public class ServidorWeb {

    public static void main(String[] args) throws IOException {

        // Cria o servidor HTTP na porta 8080.
        HttpServer servidor = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8080), 0
        );

        // Cria a rota principal do servidor.
// Carrega a página HTML do FinanceJava.
        servidor.createContext("/", exchange -> {

            Path caminho = Path.of(
                    "src/main/resources/static/index.html"
            );

            byte[] dados = Files.readAllBytes(caminho);

            exchange.getResponseHeaders().set(
                    "Content-Type", "text/html; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, dados.length);

            try (var saida = exchange.getResponseBody()) {

                saida.write(dados);

            }

        });

// Carrega o arquivo CSS.
        servidor.createContext("/style.css", exchange -> {

            Path caminho = Path.of(
                    "src/main/resources/static/style.css"
            );

            byte[] dados = Files.readAllBytes(caminho);

            exchange.getResponseHeaders().set(
                    "Content-Type", "text/css; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, dados.length);

            try (var saida = exchange.getResponseBody()) {

                saida.write(dados);

            }
        });
// Carrega o arquivo JavaScript.

        servidor.createContext("/script.js", exchange -> {

            Path caminho = Path.of(
                    "src/main/resources/static/script.js"
            );

            byte[] dados = Files.readAllBytes(caminho);

            exchange.getResponseHeaders().set(
                    "Content-Type", "text/javascript; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, dados.length);

            try (var saida = exchange.getResponseBody()) {

                saida.write(dados);

            }

        });

// Primeira rota da API REST.
        // API REST - Gerenciamento de transações.
        servidor.createContext("/api/transacoes", exchange -> {

            // Identifica o método HTTP.
            String metodo = exchange.getRequestMethod();
            // Obtém o caminho da requisição HTTP.
            String caminho = exchange.getRequestURI().getPath();

            Gson gson = new Gson();
            String resposta;
            int status;

            if (metodo.equals("GET")) {

                // Consulta as transações.
                try {

                    var transacoes = TransacaoDAO.listarTodas();

                    resposta = gson.toJson(transacoes);

                    status = 200;

                } catch (SQLException e) {

                    System.err.println(e.getMessage());

                    resposta = "{\"erro\":\"Falha na consulta\"}";

                    status = 500;

                }

            } else if (metodo.equals("POST")) {

                // Recebe os dados da requisição.
                String corpo = new String(
                        exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8
                );

                try {

                    // Converte o JSON em objeto Java.
                    TransacaoDTO novaTransacao = gson.fromJson(
                            corpo,
                            TransacaoDTO.class
                    );

                    // Valida os atributos da transação.
                    if (novaTransacao == null
                            || novaTransacao.descricao() == null
                            || novaTransacao.descricao().isBlank()
                            || novaTransacao.valor() == null
                            || novaTransacao.valor().signum() <= 0
                            || (!"Receita".equals(novaTransacao.tipo())
                            && !"Despesa".equals(novaTransacao.tipo()))) {

                        resposta = "{\"erro\":\"Dados da transação inválidos\"}";
                        status = 400;

                    } else {

                        // Cria o objeto de domínio.
                        Transacao transacao = new Transacao(
                                novaTransacao.descricao(),
                                novaTransacao.valor(),
                                novaTransacao.tipo()
                        );

                        // Grava a transação no SQLite.
                        boolean sucesso = TransacaoDAO.inserir(transacao);

                        if (sucesso) {

                            resposta = "{\"mensagem\":\"Transação cadastrada com sucesso\"}";
                            status = 201;

                        } else {

                            resposta = "{\"erro\":\"Falha ao cadastrar transação\"}";
                            status = 500;

                        }

                    }

                } catch (JsonSyntaxException e) {

                    resposta = "{\"erro\":\"JSON inválido\"}";
                    status = 400;

                }

            } else if (metodo.equals("PUT")) {

                if (caminho.matches("/api/transacoes/[0-9]+")) {

                    try {

                        String idTexto = caminho.substring(
                                "/api/transacoes/".length()
                        );

                        int id = Integer.parseInt(idTexto);

                        if (id <= 0) {

                            resposta = "{\"erro\":\"ID inválido\"}";
                            status = 400;

                        } else {

                            String corpo = new String(
                                    exchange.getRequestBody().readAllBytes(),
                                    StandardCharsets.UTF_8
                            );

                            try {

                                TransacaoDTO dadosAtualizados = gson.fromJson(
                                        corpo,
                                        TransacaoDTO.class
                                );

                                if (dadosAtualizados == null
                                        || dadosAtualizados.descricao() == null
                                        || dadosAtualizados.descricao().isBlank()
                                        || dadosAtualizados.valor() == null
                                        || dadosAtualizados.valor().signum() <= 0
                                        || (!"Receita".equals(dadosAtualizados.tipo())
                                        && !"Despesa".equals(dadosAtualizados.tipo()))) {

                                    resposta = "{\"erro\":\"Dados da transação inválidos\"}";
                                    status = 400;

                                } else {

                                    Transacao transacao = new Transacao(
                                            dadosAtualizados.descricao(),
                                            dadosAtualizados.valor(),
                                            dadosAtualizados.tipo()
                                    );

                                    int resultado = TransacaoDAO.atualizar(id, transacao);

                                    if (resultado > 0) {

                                        resposta = "{\"mensagem\":\"Transação atualizada com sucesso\"}";
                                        status = 200;

                                    } else if (resultado == 0) {

                                        resposta = "{\"erro\":\"Transação não encontrada\"}";
                                        status = 404;

                                    } else {

                                        resposta = "{\"erro\":\"Falha ao atualizar transação\"}";
                                        status = 500;

                                    }

                                }

                            } catch (JsonSyntaxException e) {

                                resposta = "{\"erro\":\"JSON inválido\"}";
                                status = 400;

                            }

                        }

                    } catch (NumberFormatException e) {

                        resposta = "{\"erro\":\"ID inválido\"}";
                        status = 400;

                    }

                } else {

                    resposta = "{\"erro\":\"URL inválida\"}";
                    status = 400;

                }

            } else if (metodo.equals("DELETE")) {

                // Verifica se a URL contém um ID válido.
                if (caminho.matches("/api/transacoes/[0-9]+")) {

                    try {

                        // Extrai o ID da URL.
                        String idTexto = caminho.substring(
                                "/api/transacoes/".length()
                        );

                        // Converte o texto em número inteiro.
                        int id = Integer.parseInt(idTexto);

                        // Valida o identificador.
                        if (id <= 0) {

                            resposta = "{\"erro\":\"ID inválido\"}";
                            status = 400;

                        } else {

                            // Exclui a transação no SQLite.
                            int resultado = TransacaoDAO.excluirPorId(id);

                            if (resultado > 0) {

                                resposta = "{\"mensagem\":\"Transação excluída com sucesso\"}";
                                status = 200;

                            } else if (resultado == 0) {

                                resposta = "{\"erro\":\"Transação não encontrada\"}";
                                status = 404;

                            } else {

                                resposta = "{\"erro\":\"Falha ao excluir transação\"}";
                                status = 500;

                            }

                        }

                    } catch (NumberFormatException e) {

                        resposta = "{\"erro\":\"ID inválido\"}";
                        status = 400;

                    }

                } else {

                    resposta = "{\"erro\":\"URL inválida\"}";
                    status = 400;

                }

            } else {

                // Método HTTP não permitido.
                resposta = "{\"erro\":\"Método não permitido\"}";

                status = 405;

                exchange.getResponseHeaders().set(
                        "Allow", "GET, POST, PUT, DELETE"
                );

            }

            byte[] dados = resposta.getBytes(
                    StandardCharsets.UTF_8
            );

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(status, dados.length);

            try (var saida = exchange.getResponseBody()) {

                saida.write(dados);

            }

        });


        // Inicia o servidor.
        servidor.start();

        System.out.println("Servidor FinanceJava iniciado!");

        System.out.println("Dashboard: http://localhost:8080");

        System.out.println("API: http://localhost:8080/api/transacoes");

    }

}
