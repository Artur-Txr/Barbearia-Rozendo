package br.com.barbershop.view;

import br.com.barbershop.controller.AgendamentoController;
import br.com.barbershop.controller.ClienteController;
import br.com.barbershop.controller.ServicoController;
import br.com.barbershop.model.Cliente;
import br.com.barbershop.model.Servico;
import br.com.barbershop.util.BotaoArredondado;
import br.com.barbershop.util.CampoArredondado;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;

public class AgendamentoFrame extends JFrame {

    private JComboBox<Cliente> comboCliente;
    private JComboBox<Servico> comboServico;
    private JFormattedTextField campoData;
    private JFormattedTextField campoHora;
    private JLabel mensagem;
    private JLabel horariosOcupados;

    public AgendamentoFrame() {
        setTitle("Cadastro de Agendamento");
        setIconImage(
                new ImageIcon(
                        getClass().getResource("/icons/logo.png")
                ).getImage()
        );
        setSize(1360, 980);
        setMinimumSize(new Dimension(1200, 900));
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(new Color(25, 25, 25));
        painel.setBorder(BorderFactory.createEmptyBorder(35, 50, 35, 50));

        JPanel box = criarBoxPrincipal();

        JLabel titulo = new JLabel("Cadastro de Agendamento", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        titulo.setForeground(Color.WHITE);

        box.add(titulo, BorderLayout.NORTH);
        box.add(criarFormulario(), BorderLayout.CENTER);
        box.add(criarAreaInferior(), BorderLayout.SOUTH);

        painel.add(box);
        add(painel);

        carregarClientes();
        carregarServicos();
        configurarAtalhos();

        campoData.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                atualizarHorariosOcupados();
            }
        });

        setVisible(true);
    }

    private JPanel criarBoxPrincipal() {
        JPanel box = new JPanel(new BorderLayout(20, 20)) {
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
        box.setPreferredSize(new Dimension(1100, 860));
        box.setBorder(BorderFactory.createEmptyBorder(45, 110, 45, 110));

        return box;
    }

    private JPanel criarFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        comboCliente = CampoArredondado.criarCombo();
        comboServico = CampoArredondado.criarCombo();

        campoData = CampoArredondado.criarComMascara("##/##/####");
        campoHora = CampoArredondado.criarComMascara("##:##");

        Dimension tamanhoCampo = new Dimension(780, 58);

        comboCliente.setPreferredSize(tamanhoCampo);
        comboServico.setPreferredSize(tamanhoCampo);
        campoData.setPreferredSize(tamanhoCampo);
        campoHora.setPreferredSize(tamanhoCampo);

        comboCliente.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        comboServico.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        campoData.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        campoHora.setFont(new Font("Segoe UI", Font.PLAIN, 20));

        horariosOcupados = new JLabel(" ", SwingConstants.CENTER);
        horariosOcupados.setFont(new Font("Segoe UI", Font.BOLD, 16));
        horariosOcupados.setForeground(new Color(255, 210, 120));
        horariosOcupados.setPreferredSize(new Dimension(780, 28));

        gbc.gridy = 0;
        formulario.add(label("Cliente:"), gbc);

        gbc.gridy++;
        formulario.add(comboCliente, gbc);

        gbc.gridy++;
        formulario.add(label("Serviço:"), gbc);

        gbc.gridy++;
        formulario.add(comboServico, gbc);

        gbc.gridy++;
        formulario.add(label("Data:"), gbc);

        gbc.gridy++;
        formulario.add(campoData, gbc);

        gbc.gridy++;
        formulario.add(horariosOcupados, gbc);

        gbc.gridy++;
        formulario.add(label("Hora:"), gbc);

        gbc.gridy++;
        formulario.add(campoHora, gbc);

        return formulario;
    }

    private JPanel criarAreaInferior() {
        JPanel area = new JPanel(new BorderLayout(0, 16));
        area.setOpaque(false);

        mensagem = new JLabel(" ", SwingConstants.CENTER);
        mensagem.setFont(new Font("Segoe UI", Font.BOLD, 21));
        mensagem.setForeground(new Color(120, 255, 160));
        mensagem.setPreferredSize(new Dimension(780, 46));
        mensagem.setMinimumSize(new Dimension(780, 46));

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

        Dimension tamanhoBotao = new Dimension(190, 60);

        btnSalvar.setPreferredSize(tamanhoBotao);
        btnLimpar.setPreferredSize(tamanhoBotao);
        btnFechar.setPreferredSize(tamanhoBotao);

        btnSalvar.setFont(new Font("Segoe UI", Font.BOLD, 19));
        btnLimpar.setFont(new Font("Segoe UI", Font.BOLD, 19));
        btnFechar.setFont(new Font("Segoe UI", Font.BOLD, 19));

        btnSalvar.addActionListener(e -> salvarAgendamento());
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
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        label.setForeground(Color.WHITE);
        return label;
    }

    private void carregarClientes() {
        comboCliente.removeAllItems();

        List<Cliente> clientes = new ClienteController().listar();

        for (Cliente cliente : clientes) {
            comboCliente.addItem(cliente);
        }
    }

    private void carregarServicos() {
        comboServico.removeAllItems();

        List<Servico> servicos = new ServicoController().listar();

        for (Servico servico : servicos) {
            comboServico.addItem(servico);
        }
    }

    private void salvarAgendamento() {
        Cliente cliente = (Cliente) comboCliente.getSelectedItem();
        Servico servico = (Servico) comboServico.getSelectedItem();

        String data = campoData.getText().trim();
        String hora = campoHora.getText().trim();
        String status = "Agendado";

        mensagem.setText(" ");

        if (cliente == null) {
            mostrarErro("Selecione um cliente.");
            return;
        }

        if (servico == null) {
            mostrarErro("Selecione um serviço.");
            return;
        }

        if (data.contains("_")) {
            mostrarErro("Informe a data completa.");
            return;
        }

        if (!dataValida(data)) {
            mostrarErro("Data inválida. Use dd/mm/aaaa.");
            return;
        }

        if (dataPassada(data)) {
            mostrarErro("Não é possível agendar em data passada.");
            return;
        }

        if (hora.contains("_")) {
            mostrarErro("Informe o horário completo.");
            return;
        }

        if (!horaValida(hora)) {
            mostrarErro("Horário inválido. Use HH:mm.");
            return;
        }

        if (horarioPassado(data, hora)) {
            mostrarErro("Não é possível agendar em horário passado.");
            return;
        }

        try {
            AgendamentoController controller = new AgendamentoController();

            controller.salvar(
                    cliente.getId(),
                    servico.getId(),
                    cliente.getNome(),
                    servico.getNome(),
                    data,
                    hora,
                    status,
                    servico.getDuracao()
            );

            mensagem.setForeground(new Color(120, 255, 160));
            mensagem.setText("Agendamento realizado com sucesso!");

            Timer timer = new Timer(800, e -> dispose());
            timer.setRepeats(false);
            timer.start();

        } catch (RuntimeException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void atualizarHorariosOcupados() {
        String data = campoData.getText().trim();

        if (data.contains("_") || !dataValida(data)) {
            horariosOcupados.setText(" ");
            return;
        }

        try {
            List<String> horarios = new AgendamentoController().listarHorariosOcupados(data);

            if (horarios.isEmpty()) {
                horariosOcupados.setForeground(new Color(120, 255, 160));
                horariosOcupados.setText("Nenhum horário ocupado nesta data.");
            } else {
                horariosOcupados.setForeground(new Color(255, 210, 120));
                horariosOcupados.setText("Horários ocupados: " + String.join(", ", horarios));
            }

        } catch (RuntimeException e) {
            horariosOcupados.setText(" ");
        }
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

    private boolean dataValida(String data) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter
                    .ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

            LocalDate.parse(data, formatter);
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    private boolean dataPassada(String data) {
        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        LocalDate dataInformada = LocalDate.parse(data, formatter);
        return dataInformada.isBefore(LocalDate.now());
    }

    private boolean horaValida(String hora) {
        try {
            String[] partes = hora.split(":");

            int h = Integer.parseInt(partes[0]);
            int m = Integer.parseInt(partes[1]);

            return h >= 0 && h <= 23 && m >= 0 && m <= 59;

        } catch (Exception e) {
            return false;
        }
    }

    private boolean horarioPassado(String data, String hora) {
        DateTimeFormatter formatterData = DateTimeFormatter
                .ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        LocalDate dataInformada = LocalDate.parse(data, formatterData);
        LocalTime horaInformada = LocalTime.parse(hora);

        return dataInformada.isEqual(LocalDate.now())
                && horaInformada.isBefore(LocalTime.now());
    }

    private void limparCampos() {
        campoData.setText("");
        campoHora.setText("");
        horariosOcupados.setText(" ");
        mensagem.setText(" ");

        if (comboCliente.getItemCount() > 0) {
            comboCliente.setSelectedIndex(0);
        }

        if (comboServico.getItemCount() > 0) {
            comboServico.setSelectedIndex(0);
        }

        SwingUtilities.invokeLater(() -> campoData.requestFocusInWindow());
    }

    private void limparCamposSemApagarMensagem() {
        campoData.setText("");
        campoHora.setText("");
        horariosOcupados.setText(" ");

        if (comboCliente.getItemCount() > 0) {
            comboCliente.setSelectedIndex(0);
        }

        if (comboServico.getItemCount() > 0) {
            comboServico.setSelectedIndex(0);
        }

        SwingUtilities.invokeLater(() -> campoData.requestFocusInWindow());
    }

    private void mostrarSucesso(String texto) {
        mensagem.setForeground(new Color(120, 255, 160));
        mensagem.setText(texto);
        mensagem.setVisible(true);
    }

    private void mostrarErro(String texto) {
        mensagem.setForeground(new Color(255, 130, 130));
        mensagem.setText(texto);
        mensagem.setVisible(true);
    }
}