package br.com.barbershop.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class CriarBanco {

    private static final String URL_SERVIDOR =
            "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";

    private static final String URL_BANCO =
            "jdbc:mysql://localhost:3306/barbershop?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";

    private static final String USUARIO =
            "barbershop";

    private static final String SENHA =
            "1234";

    public static void criarTabelas() {

        criarBancoSeNaoExistir();
        criarEstrutura();
    }

    private static void criarBancoSeNaoExistir() {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            try (
                    Connection conn = DriverManager.getConnection(
                            URL_SERVIDOR,
                            USUARIO,
                            SENHA
                    );

                    Statement stmt = conn.createStatement()
            ) {

                stmt.execute(
                        "CREATE DATABASE IF NOT EXISTS barbershop"
                );

            }

        } catch (Exception e) {

            throw new RuntimeException(
                    "Erro ao criar banco: "
                            + e.getMessage()
            );

        }
    }

    private static void criarEstrutura() {

        String sqlCliente = """
                CREATE TABLE IF NOT EXISTS cliente (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(120) NOT NULL,
                    telefone VARCHAR(30),
                    cpf VARCHAR(20)
                );
                """;

        String sqlServico = """
                CREATE TABLE IF NOT EXISTS servico (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(120) NOT NULL,
                    preco DECIMAL(10,2) DEFAULT 0,
                    duracao INT DEFAULT 30
                );
                """;

        String sqlAgendamento = """
                CREATE TABLE IF NOT EXISTS agendamento (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    id_cliente INT,
                    id_servico INT,
                    cliente VARCHAR(120) NOT NULL,
                    servico VARCHAR(120) NOT NULL,
                    data DATE NOT NULL,
                    hora TIME NOT NULL,
                    status VARCHAR(50) DEFAULT 'Agendado',

                    FOREIGN KEY(id_cliente)
                    REFERENCES cliente(id),

                    FOREIGN KEY(id_servico)
                    REFERENCES servico(id)
                );
                """;

        String sqlUsuario = """
                CREATE TABLE IF NOT EXISTS usuario (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    usuario VARCHAR(50) UNIQUE,
                    senha VARCHAR(100),
                    nivel_acesso VARCHAR(50)
                );
                """;

        String usuarioPadrao = """
                INSERT IGNORE INTO usuario
                (usuario, senha, nivel_acesso)
                VALUES
                ('admin', '123', 'Administrador')
                """;

        try (
                Connection conn = DriverManager.getConnection(
                        URL_BANCO,
                        USUARIO,
                        SENHA
                );

                Statement stmt = conn.createStatement()
        ) {

            stmt.execute(sqlCliente);
            stmt.execute(sqlServico);
            stmt.execute(sqlAgendamento);
            stmt.execute(sqlUsuario);
            stmt.execute(usuarioPadrao);

            System.out.println("Banco MySQL iniciado com sucesso.");

        } catch (Exception e) {

            throw new RuntimeException(
                    "Erro ao criar tabelas: "
                            + e.getMessage()
            );

        }
    }
}