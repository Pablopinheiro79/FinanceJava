
# FinanceJava 3.0

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk)
![SQLite](https://img.shields.io/badge/SQLite-003B57?logo=sqlite)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?logo=javascript)
![HTML5](https://img.shields.io/badge/HTML5-E34F26?logo=html5)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?logo=css3)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven)
![JUnit](https://img.shields.io/badge/JUnit-25A162?logo=junit5)
![Version](https://img.shields.io/badge/Version-3.0.0-blue)
![Tests](https://img.shields.io/badge/Tests-21%20passed-brightgreen)

## Sobre o projeto

O FinanceJava é um sistema de gerenciamento de finanças pessoais desenvolvido em Java, com interface web responsiva, dashboard financeiro, API REST e persistência de dados em SQLite.

O projeto foi desenvolvido durante a graduação em Engenharia de Software, com foco na aplicação prática de conceitos de programação, arquitetura de sistemas, banco de dados, desenvolvimento web e testes automatizados.

Sua evolução ocorreu de forma incremental, partindo de uma aplicação de terminal até a construção de um sistema web integrado.


## Dashboard financeiro

Interface web do FinanceJava 3.0, apresentando indicadores financeiros, gráficos interativos e gerenciamento de transações.

![Dashboard FinanceJava 3.0](docs/images/dashboard.png)

*Dashboard demonstrativo com dados fictícios.*


## Funcionalidades

- Cadastro de receitas e despesas.
- Consulta de transações financeiras.
- Edição de descrição, valor e tipo.
- Exclusão de transações por ID.
- Cálculo automático do saldo.
- Indicadores de receitas e despesas.
- Dashboard financeiro interativo.
- Gráficos dinâmicos de barras e rosca.
- Pesquisa de transações por descrição.
- Filtros por tipo de movimentação.
- Interface web responsiva.
- API REST com operações CRUD.
- Validação de dados no frontend e backend.
- Persistência permanente em SQLite.
- Migração de dados CSV para SQLite.
- Interface alternativa por terminal.
- Testes automatizados.

## Tecnologias utilizadas

| Tecnologia | Aplicação |
|---|---|
| Java | Desenvolvimento do backend |
| HTML5 | Estrutura da interface web |
| CSS3 | Estilização e responsividade |
| JavaScript | Interatividade do frontend |
| Chart.js | Gráficos financeiros |
| Java HttpServer | Servidor HTTP |
| Gson | Serialização e desserialização JSON |
| SQLite | Banco de dados |
| JDBC | Comunicação com o banco |
| SQL | Manipulação dos registros |
| BigDecimal | Precisão decimal no backend |
| Apache Maven | Gerenciamento de dependências |
| JUnit 5 | Testes automatizados |
| Git e GitHub | Controle de versão |
| Visual Studio Code | Ambiente de desenvolvimento |

## Arquitetura do sistema

O sistema utiliza uma arquitetura com separação de responsabilidades entre apresentação, processamento das requisições e persistência de dados.

```mermaid
flowchart TD
    A[Interface Web - HTML CSS JS]
    B[API REST - ServidorWeb]
    C[TransacaoDTO - Gson]
    D[Transacao - Modelo de dominio]
    E[TransacaoDAO]
    F[ConexaoSQLite]
    G[(Banco SQLite)]
    H[Interface Terminal - Main]

    A <-->|HTTP e JSON| B
    B --> C
    C --> D
    B --> E
    H --> E
    E --> F
    F --> G
```

## API REST

A comunicação entre frontend e backend utiliza requisições HTTP e dados no formato JSON.

| Método | Endpoint | Operação |
|---|---|---|
| GET | /api/transacoes | Consultar transações |
| POST | /api/transacoes | Cadastrar transação |
| PUT | /api/transacoes/{id} | Atualizar transação |
| DELETE | /api/transacoes/{id} | Excluir transação |

### Exemplo de JSON

```json
{
    "descricao": "Salario mensal",
    "valor": 5000.00,
    "tipo": "Receita"
}
```

### Códigos HTTP utilizados

| Código | Significado |
|---|---|
| 200 | Operação realizada com sucesso |
| 201 | Registro criado |
| 400 | Requisição ou dados inválidos |
| 404 | Transação não encontrada |
| 405 | Método não permitido |
| 500 | Erro interno do servidor |

## Estrutura do projeto

```text
FinanceJava/
├── src/
│   ├── main/
│   │   ├── java/com/financejava/
│   │   │   ├── Main.java
│   │   │   ├── Conta.java
│   │   │   ├── Transacao.java
│   │   │   ├── TransacaoDTO.java
│   │   │   ├── TransacaoDAO.java
│   │   │   ├── ConexaoSQLite.java
│   │   │   ├── ArquivoTransacoes.java
│   │   │   ├── MigradorCSV.java
│   │   │   └── ServidorWeb.java
│   │   └── resources/
│   │       ├── schema.sql
│   │       └── static/
│   │           ├── index.html
│   │           ├── style.css
│   │           └── script.js
│   └── test/java/com/financejava/
│       ├── ContaTest.java
│       └── TransacaoDAOTest.java
├── exemplo.csv
├── pom.xml
├── .gitignore
└── README.md
```

## Banco de dados

O FinanceJava utiliza SQLite para armazenar permanentemente as movimentações financeiras.

A tabela `transacoes` possui a seguinte estrutura:

| Campo | Tipo | Finalidade |
|---|---|---|
| id | INTEGER | Identificador único |
| descricao | TEXT | Descrição da transação |
| valor | TEXT | Valor financeiro |
| tipo | TEXT | Receita ou Despesa |

O backend utiliza BigDecimal para preservar a precisão decimal dos valores financeiros.

Os arquivos de banco de dados são ignorados pelo Git, evitando sua inclusão acidental no repositório.

## Testes automatizados

O projeto utiliza JUnit 5 para validar a lógica de negócio e as operações de persistência.

| Categoria | Quantidade |
|---|---:|
| Testes unitários | 13 |
| Testes de integração | 8 |
| Total | 21 |
| Aprovados | 21 |
| Falhas | 0 |

Última execução informada: 02/12/2026.

Os testes de integração utilizam bancos de dados temporários, preservando os registros da aplicação.

As operações da API REST e da interface web também foram verificadas por meio de testes manuais.

Para executar os testes com o Maven:

```bash
mvn test
```

## Como executar

### Pré-requisitos

- JDK compatível com a versão configurada no pom.xml.
- Apache Maven ou suporte Maven integrado à IDE.
- Git.
- Navegador web.
- Conexão com a internet para carregar o Chart.js via CDN.

### Clonar o repositório

```bash
git clone https://github.com/Pablopinheiro79/FinanceJava.git
cd FinanceJava
```

### Executar a interface web

1. Abra a pasta FinanceJava no Visual Studio Code.
2. Aguarde o carregamento das dependências Maven.
3. Execute a classe ServidorWeb.java.
4. Acesse o endereço abaixo no navegador.

```text
http://localhost:8080
```

### Executar a interface por terminal

Execute a classe Main.java e utilize as opções apresentadas no menu.

Mantenha a pasta principal do projeto como diretório de execução.

## Conceitos de Engenharia de Software aplicados

- Programação Orientada a Objetos.
- Encapsulamento e abstração.
- Modularização.
- Separação de responsabilidades.
- Padrão DAO.
- Padrão DTO.
- Arquitetura cliente-servidor.
- API REST.
- Operações CRUD.
- Protocolo HTTP.
- Comunicação assíncrona.
- Serialização e desserialização JSON.
- Persistência de dados.
- Tratamento de exceções.
- Validação de entradas.
- Refatoração de código.
- Testes unitários.
- Testes de integração.
- Testes de regressão.
- Controle de versão.
- Desenvolvimento incremental.

## Evolução do projeto

### Versão 1.0 - Concluída

- Interface por terminal.
- Programação Orientada a Objetos.
- Operações CRUD.
- Persistência em CSV.
- 13 testes automatizados.

### Versão 2.0 - Concluída

- Integração com SQLite.
- Comunicação JDBC.
- Implementação do padrão DAO.
- Migração de dados CSV para SQLite.
- Refatoração da aplicação.
- 20 testes automatizados.

### Versão 3.0 - Implementação concluída

- Interface web responsiva.
- Dashboard financeiro.
- Gráficos interativos.
- Indicadores financeiros.
- API REST com CRUD completo.
- Integração entre frontend e backend.
- Persistência permanente das operações.
- 21 testes automatizados.

### Versão 4.0 - Planejada

- Migração do backend para Spring Boot.
- Spring Data JPA e Hibernate.
- Autenticação e autorização.
- Spring Security.
- Categorias de receitas e despesas.
- Filtros por período.
- Relatórios financeiros.
- Testes automatizados da API.
- Aprimoramento da segurança.
- Preparação para implantação em nuvem.

## Limitações atuais

O FinanceJava 3.0 é um projeto acadêmico destinado à execução local.

A aplicação ainda não possui autenticação, autorização de usuários ou mecanismos completos de segurança para disponibilização pública na internet.

## Objetivo acadêmico

Consolidar os conhecimentos adquiridos durante a graduação em Engenharia de Software, desenvolver experiência prática e construir um portfólio profissional de desenvolvimento de sistemas.

## Autor

**Pablo Pinheiro**

Estudante de Engenharia de Software.

GitHub: https://github.com/Pablopinheiro79

---

FinanceJava - Projeto acadêmico em evolução.
