
# FinanceJava 2.0

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk)
![SQLite](https://img.shields.io/badge/SQLite-003B57?logo=sqlite)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven)
![JUnit](https://img.shields.io/badge/JUnit-25A162?logo=junit5)
![Version](https://img.shields.io/badge/Version-2.0.0-blue)
![Tests](https://img.shields.io/badge/Tests-20%20passed-brightgreen)

## Sobre o projeto

O FinanceJava é um sistema de controle de finanças
pessoais desenvolvido em Java, com aplicação dos
conceitos de Programação Orientada a Objetos (POO),
persistência de dados e testes automatizados.

O projeto foi desenvolvido durante a graduação em
Engenharia de Software, com foco na aplicação prática
de conceitos de desenvolvimento de sistemas.

## Funcionalidades

- Cadastro de receitas.
- Cadastro de despesas.
- Listagem de transações.
- Consulta de saldo.
- Edição de valores e descrições.
- Exclusão de transações por ID.
- Validação dos dados informados pelo usuário.
- Armazenamento permanente em SQLite.
- Migração de dados CSV para SQLite.
- Testes automatizados.

## Tecnologias utilizadas

- Java
- Programação Orientada a Objetos (POO)
- SQLite
- JDBC
- Apache Maven
- JUnit 5
- SQL
- Git
- GitHub
- Visual Studio Code

## Conceitos de Engenharia de Software

- Encapsulamento.
- Abstração.
- Modularização.
- Separação de responsabilidades.
- Padrão DAO (Data Access Object).
- Operações CRUD.
- Tratamento de exceções.
- Persistência de dados.
- Refatoração de código.
- Testes unitários.
- Testes de integração.
- Testes de regressão.
- Controle de versão.

## Arquitetura do sistema

    Main.java
        |
        +-- Transacao.java
        |
        +-- TransacaoDAO.java
                |
                +-- ConexaoSQLite.java
                        |
                        +-- financejava.db

## Banco de dados

O sistema utiliza SQLite para armazenar as
transações financeiras de forma permanente.

A tabela transacoes possui os seguintes campos:

| Campo     | Tipo    | Finalidade              |
|-----------|---------|-------------------------|
| id        | INTEGER | Identificador único     |
| descricao | TEXT    | Descrição da transação  |
| valor     | TEXT    | Valor financeiro        |
| tipo      | TEXT    | Receita ou despesa      |

Os valores financeiros são manipulados com
BigDecimal, evitando problemas de precisão
associados aos tipos float e double.

## Testes automatizados

O projeto utiliza JUnit 5 para validar suas
principais funcionalidades.

| Categoria            | Quantidade |
|----------------------|------------|
| Testes unitários     | 13         |
| Testes de integração | 7          |
| Total                | 20         |
| Falhas               | 0          |
| Erros                | 0          |

Última execução: 30/11/2026.

Resultado: BUILD SUCCESS.

Os testes de integração utilizam bancos
temporários, preservando os dados da aplicação.

## Como executar

1. Clonar o repositório.
2. Abrir o projeto no Visual Studio Code.
3. Configurar o ambiente Java e Maven.
4. Aguardar o carregamento das dependências.
5. Executar a classe Main.java.

Para executar os testes pelo Maven:

    mvn test

## Evolução do projeto

### Versão 1.0 - Concluída

- Programação Orientada a Objetos.
- Interface por terminal.
- Armazenamento em CSV.
- Operações CRUD.
- Testes unitários.

### Versão 2.0 - Concluída

- Integração com SQLite.
- Comunicação JDBC.
- Implementação do padrão DAO.
- Migração de dados.
- Refatoração do sistema.
- Testes de integração.
- 20 testes automatizados aprovados.

### Versão 3.0 - Planejada

- Interface gráfica web.
- HTML, CSS e JavaScript.
- Dashboard financeiro.
- Gráficos de receitas e despesas.
- Indicadores financeiros.
- Formulários interativos.

### Versão 4.0 - Planejada

- Spring Boot.
- API REST.
- Autenticação de usuários.
- Segurança da aplicação.
- Arquitetura web profissional.

## Autor

Pablo Pinheiro

Estudante de Engenharia de Software.

GitHub:
https://github.com/Pablopinheiro79
