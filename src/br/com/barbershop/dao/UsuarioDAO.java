package br.com.barbershop.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UsuarioDAO {

    public boolean validarLogin(String usuario, String senha) {

        String sql = """
                SELECT id, usuario, senha, nivel_acesso
                FROM usuario
                WHERE usuario = ?
                AND senha = ?
                """;

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setString(1, usuario);
            stmt.setString(2, senha);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {

            throw new RuntimeException(
                    "Erro ao validar login: " + e.getMessage()
            );

        }
    }
}