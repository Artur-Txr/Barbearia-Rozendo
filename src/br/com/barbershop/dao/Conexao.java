package br.com.barbershop.dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexao {

    private static final String URL =
            "jdbc:mysql://localhost:3306/barbershop?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";

    private static final String USUARIO =
            "barbershop";

    private static final String SENHA =
            "1234";

    public static Connection conectar() {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                    URL,
                    USUARIO,
                    SENHA
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Erro ao conectar ao MySQL: "
                            + e.getMessage()
            );

        }
    }
}