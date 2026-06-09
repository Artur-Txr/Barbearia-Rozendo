package br.com.barbershop.view;

import br.com.barbershop.controller.ClienteController;
import br.com.barbershop.util.BotaoArredondado;
import br.com.barbershop.util.CampoArredondado;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class ClienteFrame extends JFrame {

    private CampoArredondado campoNome;
    private JFormattedTextField campoTelefone;
    private JFormattedTextField campoCpf;

    private JLabel msgNome;
    private JLabel msgTelefone;
    private JLabel msgCpf;
    private JLabel mensagem;

    private ClienteController controller = new ClienteController();

    public ClienteFrame() {

        setTitle("Cadastro de Cliente");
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

        JLabel titulo = new JLabel("Cadastro de Cliente", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 44));
        titulo.setForeground(Color.WHITE);

        box.add(titulo, BorderLayout.NORTH);
        box.add(criarFormulario(), BorderLayout.CENTER);
        box.add(criarAreaInferior(), BorderLayout.SOUTH);

        painel.add(box);
        add(painel);

        configurarValidacaoAoDigitar();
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

        gbc.insets = new Insets(9, 0, 9, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        campoNome = new CampoArredondado("Digite nome e sobrenome");
        campoTelefone = CampoArredondado.criarComMascara("(##) #####-####");
        campoCpf = CampoArredondado.criarComMascara("###.###.###-##");

        campoNome.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        campoTelefone.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        campoCpf.setFont(new Font("Segoe UI", Font.PLAIN, 20));

        campoNome.setPreferredSize(new Dimension(780, 62));
        campoTelefone.setPreferredSize(new Dimension(780, 62));
        campoCpf.setPreferredSize(new Dimension(780, 62));

        msgNome = criarMensagemCampo();
        msgTelefone = criarMensagemCampo();
        msgCpf = criarMensagemCampo();

        gbc.gridy = 0;
        formulario.add(label("Nome:"), gbc);

        gbc.gridy++;
        formulario.add(campoNome, gbc);

        gbc.gridy++;
        formulario.add(msgNome, gbc);

        gbc.gridy++;
        formulario.add(label("Telefone:"), gbc);

        gbc.gridy++;
        formulario.add(campoTelefone, gbc);

        gbc.gridy++;
        formulario.add(msgTelefone, gbc);

        gbc.gridy++;
        formulario.add(label("CPF:"), gbc);

        gbc.gridy++;
        formulario.add(campoCpf, gbc);

        gbc.gridy++;
        formulario.add(msgCpf, gbc);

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

    private JLabel criarMensagemCampo() {
        JLabel label = new JLabel(" ", SwingConstants.LEFT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(new Color(255, 130, 130));
        label.setPreferredSize(new Dimension(780, 30));
        return label;
    }

    private JPanel criarPainelBotoes() {

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 0));
        botoes.setOpaque(false);

        JButton btnSalvar = new BotaoArredondado("Salvar");
        JButton btnLimpar = new BotaoArredondado("Limpar");
        JButton btnFechar = new BotaoArredondado("Fechar");

        btnSalvar.setPreferredSize(new Dimension(190, 62));
        btnLimpar.setPreferredSize(new Dimension(190, 62));
        btnFechar.setPreferredSize(new Dimension(190, 62));

        btnSalvar.setFont(new Font("Segoe UI", Font.BOLD, 19));
        btnLimpar.setFont(new Font("Segoe UI", Font.BOLD, 19));
        btnFechar.setFont(new Font("Segoe UI", Font.BOLD, 19));

        btnSalvar.addActionListener(e -> salvarCliente());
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

    private void configurarValidacaoAoDigitar() {
        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                validarDuplicidadeNaTela();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                validarDuplicidadeNaTela();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                validarDuplicidadeNaTela();
            }
        };

        campoNome.getDocument().addDocumentListener(listener);
        campoTelefone.getDocument().addDocumentListener(listener);
        campoCpf.getDocument().addDocumentListener(listener);
    }

    private boolean validarDuplicidadeNaTela() {

        boolean temErro = false;

        String nome = campoNome.getText().trim();
        String telefone = campoTelefone.getText();
        String cpf = campoCpf.getText();

        msgNome.setText(" ");
        msgTelefone.setText(" ");
        msgCpf.setText(" ");

        if (!nome.isEmpty() && nome.split("\\s+").length < 2) {
            msgNome.setText("Informe nome e sobrenome.");
            temErro = true;
        }

        if (nome.split("\\s+").length >= 2 && controller.nomeExiste(nome)) {
            msgNome.setText("Já existe um cliente com esse nome.");
            temErro = true;
        }

        if (!telefone.contains("_") && controller.telefoneExiste(telefone)) {
            msgTelefone.setText("Já existe um cliente com esse telefone.");
            temErro = true;
        }

        if (!cpf.contains("_") && controller.cpfExiste(cpf)) {
            msgCpf.setText("Já existe um cliente com esse CPF.");
            temErro = true;
        }

        return !temErro;
    }

    private void configurarAtalhos() {

        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"),
                "fechar"
        );

        root.getActionMap().put(
                "fechar",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        dispose();
                    }
                }
        );
    }

    private void salvarCliente() {

        String nome = campoNome.getText().trim();
        String telefone = campoTelefone.getText();
        String cpf = campoCpf.getText();

        mensagem.setText(" ");

        if (nome.isEmpty()
                || nome.split("\\s+").length < 2
                || telefone.contains("_")
                || cpf.contains("_")
                || !validarDuplicidadeNaTela()) {
            return;
        }

        try {
            controller.salvar(nome, telefone, cpf);

            mensagem.setForeground(new Color(120, 255, 160));
            mensagem.setText("Cliente cadastrado com sucesso!");

            Timer timer = new Timer(800, e -> dispose());
            timer.setRepeats(false);
            timer.start();

        } catch (RuntimeException e) {
            mensagem.setText(" ");
        }
    }

    private void limparCampos() {

        campoNome.setText("");
        campoTelefone.setText("");
        campoCpf.setText("");

        msgNome.setText(" ");
        msgTelefone.setText(" ");
        msgCpf.setText(" ");
        mensagem.setText(" ");

        SwingUtilities.invokeLater(() -> campoNome.requestFocusInWindow());
    }

    private void limparCamposSemApagarMensagem() {

        campoNome.setText("");
        campoTelefone.setText("");
        campoCpf.setText("");

        msgNome.setText(" ");
        msgTelefone.setText(" ");
        msgCpf.setText(" ");

        SwingUtilities.invokeLater(() -> campoNome.requestFocusInWindow());
    }
}