package br.com.barbershop.util;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class Estilo {

    public static final Color FUNDO = new Color(28, 28, 28);
    public static final Color CARD = new Color(40, 40, 40);
    public static final Color DOURADO = new Color(196, 151, 74);
    public static final Color TEXTO = Color.WHITE;

    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font PADRAO = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOTAO = new Font("Segoe UI", Font.BOLD, 14);

    public static JButton botao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(BOTAO);
        botao.setBackground(DOURADO);
        botao.setForeground(Color.BLACK);
        botao.setFocusPainted(false);
        return botao;
    }

    public static JLabel titulo(String texto) {
        JLabel label = new JLabel(texto, SwingConstants.CENTER);
        label.setFont(TITULO);
        label.setForeground(TEXTO);
        return label;
    }

    public static JLabel label(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(PADRAO);
        label.setForeground(TEXTO);
        return label;
    }

    public static JTextField campoTexto() {
        JTextField campo = new JTextField();
        campo.setFont(PADRAO);
        return campo;
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setFont(PADRAO);
        tabela.setRowHeight(28);
        tabela.setSelectionBackground(DOURADO);
        tabela.setSelectionForeground(Color.BLACK);

        JTableHeader header = tabela.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }
}