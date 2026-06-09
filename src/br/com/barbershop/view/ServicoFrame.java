package br.com.barbershop.view;

import br.com.barbershop.controller.ServicoController;
import br.com.barbershop.util.BotaoArredondado;
import br.com.barbershop.util.CampoArredondado;

import javax.swing.*;
import java.awt.*;

public class ServicoFrame extends JFrame {

    private CampoArredondado campoNome;
    private CampoArredondado campoPreco;
    private CampoArredondado campoDuracao;
    private JLabel mensagem;

    public ServicoFrame() {
        setTitle("Cadastro de Serviço");
        setIconImage(
                new ImageIcon(
                        getClass().getResource("/icons/logo.png")
                ).getImage()
        );
        setSize(1320, 930);
        setMinimumSize(new Dimension(1150, 850));
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(new Color(25, 25, 25));
        painel.setBorder(BorderFactory.createEmptyBorder(40, 55, 40, 55));

        JPanel box = criarBoxPrincipal();

        JLabel titulo = new JLabel("Cadastro de Serviço", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 44));
        titulo.setForeground(Color.WHITE);

        box.add(titulo, BorderLayout.NORTH);
        box.add(criarFormulario(), BorderLayout.CENTER);
        box.add(criarAreaInferior(), BorderLayout.SOUTH);

        painel.add(box);
        add(painel);

        configurarAtalhos();

        SwingUtilities.invokeLater(() -> campoNome.requestFocusInWindow());

        setVisible(true);
    }

    private JPanel criarBoxPrincipal() {
        JPanel box = new JPanel(new BorderLayout(28, 28)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(0, 0, 0, 90));
                g2.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 10, 35, 35);

                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(0, 0, getWidth() - 10, getHeight() - 10, 35, 35);

                g2.setColor(new Color(0, 0, 0, 120));
                g2.fillRoundRect(0, 0, getWidth() - 10, getHeight() - 10, 35, 35);

                g2.setColor(new Color(255, 255, 255, 65));
                g2.drawRoundRect(0, 0, getWidth() - 11, getHeight() - 11, 35, 35);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        box.setOpaque(false);
        box.setPreferredSize(new Dimension(1050, 800));
        box.setBorder(BorderFactory.createEmptyBorder(60, 110, 60, 110));

        return box;
    }

    private JPanel criarFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(14, 0, 14, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        campoNome = new CampoArredondado("Ex: Corte Masculino");
        campoPreco = new CampoArredondado("Ex: 30.00");
        campoDuracao = new CampoArredondado("Ex: 30");

        campoNome.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        campoPreco.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        campoDuracao.setFont(new Font("Segoe UI", Font.PLAIN, 20));

        Dimension tamanhoCampo = new Dimension(780, 62);

        campoNome.setPreferredSize(tamanhoCampo);
        campoPreco.setPreferredSize(tamanhoCampo);
        campoDuracao.setPreferredSize(tamanhoCampo);

        gbc.gridy = 0;
        formulario.add(label("Nome:"), gbc);

        gbc.gridy++;
        formulario.add(campoNome, gbc);

        gbc.gridy++;
        formulario.add(label("Preço:"), gbc);

        gbc.gridy++;
        formulario.add(campoPreco, gbc);

        gbc.gridy++;
        formulario.add(label("Duração em minutos:"), gbc);

        gbc.gridy++;
        formulario.add(campoDuracao, gbc);

        return formulario;
    }

    private JPanel criarAreaInferior() {
        JPanel area = new JPanel(new BorderLayout(0, 18));
        area.setOpaque(false);

        mensagem = new JLabel(" ", SwingConstants.CENTER);
        mensagem.setFont(new Font("Segoe UI", Font.BOLD, 22));
        mensagem.setForeground(new Color(120, 255, 160));
        mensagem.setPreferredSize(new Dimension(780, 50));
        mensagem.setMinimumSize(new Dimension(780, 50));

        area.add(mensagem, BorderLayout.NORTH);
        area.add(criarPainelBotoes(), BorderLayout.CENTER);

        return area;
    }

    private JPanel criarPainelBotoes() {
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 0));
        botoes.setOpaque(false);

        JButton btnSalvar = new BotaoArredondado("Salvar");
        JButton btnLimpar = new BotaoArredondado("Limpar");
        JButton btnFechar = new BotaoArredondado("Fechar");

        Dimension tamanhoBotao = new Dimension(190, 62);

        btnSalvar.setPreferredSize(tamanhoBotao);
        btnLimpar.setPreferredSize(tamanhoBotao);
        btnFechar.setPreferredSize(tamanhoBotao);

        btnSalvar.setFont(new Font("Segoe UI", Font.BOLD, 19));
        btnLimpar.setFont(new Font("Segoe UI", Font.BOLD, 19));
        btnFechar.setFont(new Font("Segoe UI", Font.BOLD, 19));

        btnSalvar.addActionListener(e -> salvarServico());
        btnLimpar.addActionListener(e -> limparCampos());
        btnFechar.addActionListener(e -> dispose());

        botoes.add(btnSalvar);
        botoes.add(btnLimpar);
        botoes.add(btnFechar);

        getRootPane().setDefaultButton(btnSalvar);

        return botoes;
    }

    private JLabel label(String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 21));
        return label;
    }

    private void configurarAtalhos() {
        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"),
                "fechar"
        );

        root.getActionMap().put("fechar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("control L"),
                "limpar"
        );

        root.getActionMap().put("limpar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                limparCampos();
            }
        });
    }

    private void salvarServico() {
        String nome = campoNome.getText().trim();
        String preco = campoPreco.getText().trim();
        String duracao = campoDuracao.getText().trim();

        mensagem.setText(" ");

        try {
            new ServicoController().salvar(nome, preco, duracao);

            limparCamposSemApagarMensagem();

            SwingUtilities.invokeLater(() -> {
                mensagem.setForeground(new Color(120, 255, 160));
                mensagem.setText("Serviço cadastrado com sucesso!");
                mensagem.revalidate();
                mensagem.repaint();
            });

            Timer timer = new Timer(4000, e -> mensagem.setText(" "));
            timer.setRepeats(false);
            timer.start();

        } catch (RuntimeException e) {
            mensagem.setForeground(new Color(255, 130, 130));
            mensagem.setText(e.getMessage());
        }
    }

    private void limparCampos() {
        campoNome.setText("");
        campoPreco.setText("");
        campoDuracao.setText("");
        mensagem.setText(" ");

        SwingUtilities.invokeLater(() -> campoNome.requestFocusInWindow());
    }

    private void limparCamposSemApagarMensagem() {
        campoNome.setText("");
        campoPreco.setText("");
        campoDuracao.setText("");

        SwingUtilities.invokeLater(() -> campoNome.requestFocusInWindow());
    }
}