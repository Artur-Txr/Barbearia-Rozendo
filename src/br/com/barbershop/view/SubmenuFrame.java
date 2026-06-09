package br.com.barbershop.view;

import javax.swing.*;
import java.awt.*;

public class SubmenuFrame extends JFrame {

    public SubmenuFrame(String titulo, String opcao1, String opcao2, Runnable acao1, Runnable acao2) {
        setTitle(titulo);
        setIconImage(
                new ImageIcon(
                        getClass().getResource("/icons/logo.png")
                ).getImage()
        );
        setSize(450, 330);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(new Color(18, 18, 18));
        painel.setBorder(BorderFactory.createEmptyBorder(30, 45, 30, 45));

        JLabel labelTitulo = new JLabel(titulo, SwingConstants.CENTER);
        labelTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        labelTitulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Escolha uma opção", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(new Color(190, 190, 190));

        JPanel topo = new JPanel(new GridLayout(2, 1, 5, 5));
        topo.setBackground(new Color(18, 18, 18));
        topo.add(labelTitulo);
        topo.add(subtitulo);

        JPanel centro = new JPanel(new GridLayout(2, 1, 18, 18));
        centro.setBackground(new Color(18, 18, 18));
        centro.setBorder(BorderFactory.createEmptyBorder(30, 0, 25, 0));

        JButton btnOpcao1 = criarBotao(opcao1);
        JButton btnOpcao2 = criarBotao(opcao2);

        centro.add(btnOpcao1);
        centro.add(btnOpcao2);

        JButton btnFechar = criarBotaoSecundario("Fechar");

        painel.add(topo, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);
        painel.add(btnFechar, BorderLayout.SOUTH);

        btnOpcao1.addActionListener(e -> {
            dispose();
            acao1.run();
        });

        btnOpcao2.addActionListener(e -> {
            dispose();
            acao2.run();
        });

        btnFechar.addActionListener(e -> dispose());

        add(painel);
        setVisible(true);
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 16));
        botao.setBackground(new Color(166, 43, 63));
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(13, 20, 13, 20));
        return botao;
    }

    private JButton criarBotaoSecundario(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 14));
        botao.setBackground(new Color(60, 60, 60));
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return botao;
    }
}