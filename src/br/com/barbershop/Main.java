package br.com.barbershop;

import br.com.barbershop.dao.CriarBanco;
import br.com.barbershop.view.LoginFrame;

public class Main {
    public static void main(String[] args) {
        CriarBanco.criarTabelas();
        new LoginFrame();
    }
}