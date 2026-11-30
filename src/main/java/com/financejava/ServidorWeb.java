package com.financejava;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import com.google.gson.Gson;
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
            
            // Identifica o método HTTP da requisição.
            String metodo = exchange.getRequestMethod();

            System.out.println("Método recebido: " + metodo);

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
        servidor.createContext("/api/transacoes", exchange -> {

            Gson gson = new Gson();
            String resposta;
            int status;

            try {
                var transacoes = TransacaoDAO.listarTodas();
                resposta = gson.toJson(transacoes);
                status = 200;
            } catch (SQLException e) {
                System.err.println("Erro na consulta: " + e.getMessage());
                resposta = "{\"erro\":\"Não foi possível consultar as transações.\"}";
                status = 500;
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

        // Teste temporário da consulta ao SQLite.
        try {

            var transacoes = TransacaoDAO.listarTodas();

            System.out.println("Transações recuperadas: "
                    + transacoes.size());

            for (TransacaoDTO transacao : transacoes) {

                System.out.println(transacao);

            }

        } catch (SQLException e) {

            System.out.println("Erro na consulta: "
                    + e.getMessage());

        }

        // Inicia o servidor.
        servidor.start();

        System.out.println("Servidor FinanceJava iniciado!");

        System.out.println("Dashboard: http://localhost:8080");

        System.out.println("API: http://localhost:8080/api/transacoes");

    }

}
