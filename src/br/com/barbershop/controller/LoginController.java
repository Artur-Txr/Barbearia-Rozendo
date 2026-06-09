package br.com.barbershop.controller;

import br.com.barbershop.dao.UsuarioDAO;

public class LoginController {

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public boolean validarCampos(String usuario, String senha) {

        return !(usuario == null
                || senha == null
                || usuario.trim().isEmpty()
                || senha.trim().isEmpty()
                || usuario.equals("Digite seu usuário")
                || senha.equals("Digite sua senha"));
    }

    public boolean autenticar(String usuario, String senha) {
        return usuarioDAO.validarLogin(usuario, senha);
    }
}