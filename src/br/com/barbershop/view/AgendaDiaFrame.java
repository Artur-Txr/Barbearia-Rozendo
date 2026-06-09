package br.com.barbershop.view;

import br.com.barbershop.controller.AgendamentoController;
import br.com.barbershop.model.Agendamento;
import br.com.barbershop.util.BotaoArredondado;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AgendaDiaFrame extends JFrame {

    private JFormattedTextField campoData;
    private JTable tabela;
    private DefaultTableModel modelo;
    private JLabel labelStatus;
    private Timer timerAgenda;

    public AgendaDiaFrame() {

        setTitle("Agenda do Dia");
        setIconImage(
                new ImageIcon(
                        getClass().getResource("/icons/logo.png")
                ).getImage()
        );
        setSize(1180, 720);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(new Color(25, 25, 25));
        painel.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

        JPanel box = criarBoxPrincipal();

        JLabel titulo = new JLabel("Agenda do Dia", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titulo.setForeground(Color.WHITE);

        JPanel cabecalho = new JPanel(new BorderLayout(0, 18));
        cabecalho.setOpaque(false);
        cabecalho.add(titulo, BorderLayout.NORTH);
        cabecalho.add(criarPainelTopo(), BorderLayout.CENTER);

        box.add(cabecalho, BorderLayout.NORTH);
        box.add(criarTabela(), BorderLayout.CENTER);
        box.add(criarAreaInferior(), BorderLayout.SOUTH);

        painel.add(box, BorderLayout.CENTER);
        add(painel);

        preencherDataHoje();
        buscarAgenda();

        timerAgenda = new Timer(10000, e -> {
            buscarAgenda();

            if (tabela != null) {
                tabela.repaint();
            }
        });

        timerAgenda.start();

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
        box.setBorder(BorderFactory.createEmptyBorder(30, 40, 35, 40));

        return box;
    }

    private JPanel criarPainelTopo() {

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        topo.setOpaque(false);

        JLabel labelData = new JLabel("Data:");
        labelData.setForeground(Color.WHITE);
        labelData.setFont(new Font("Segoe UI", Font.BOLD, 16));

        campoData = criarCampoData();
        campoData.setPreferredSize(new Dimension(150, 45));

        JButton btnBuscar = new BotaoArredondado("Buscar");
        JButton btnHoje = new BotaoArredondado("Hoje");
        JButton btnAtualizar = new BotaoArredondado("Atualizar");
        JButton btnConcluir = new BotaoArredondado("Concluir");
        JButton btnCancelar = new BotaoArredondado("Cancelar");
        JButton btnFechar = new BotaoArredondado("Fechar");

        configurarBotao(btnBuscar, 115, 45);
        configurarBotao(btnHoje, 100, 45);
        configurarBotao(btnAtualizar, 130, 45);
        configurarBotao(btnConcluir, 130, 45);
        configurarBotao(btnCancelar, 130, 45);
        configurarBotao(btnFechar, 115, 45);

        topo.add(labelData);
        topo.add(campoData);
        topo.add(btnBuscar);
        topo.add(btnHoje);
        topo.add(btnAtualizar);
        topo.add(btnConcluir);
        topo.add(btnCancelar);
        topo.add(btnFechar);

        btnBuscar.addActionListener(e -> buscarAgenda());

        btnAtualizar.addActionListener(e -> buscarAgenda());

        btnHoje.addActionListener(e -> {
            preencherDataHoje();
            buscarAgenda();
        });

        btnConcluir.addActionListener(e -> concluirAgendamento());

        btnCancelar.addActionListener(e -> cancelarAgendamento());

        btnFechar.addActionListener(e -> dispose());

        return topo;
    }

    private void configurarBotao(JButton botao, int largura, int altura) {
        botao.setPreferredSize(new Dimension(largura, altura));
        botao.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private JScrollPane criarTabela() {

        modelo = new DefaultTableModel();

        modelo.addColumn("ID");
        modelo.addColumn("Cliente");
        modelo.addColumn("Serviço");
        modelo.addColumn("Data");
        modelo.addColumn("Hora");
        modelo.addColumn("Status");

        tabela = new JTable(modelo);

        tabela.setRowHeight(44);
        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tabela.setSelectionBackground(new Color(166, 43, 63));
        tabela.setSelectionForeground(Color.WHITE);
        tabela.setGridColor(new Color(210, 210, 210));
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setBackground(new Color(245, 245, 245));
        tabela.setForeground(new Color(30, 30, 30));
        tabela.setFillsViewportHeight(true);

        tabela.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(230);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(230);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(150);

        tabela.setDefaultRenderer(
                Object.class,
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {

                        Component c =
                                super.getTableCellRendererComponent(
                                        table,
                                        value,
                                        isSelected,
                                        hasFocus,
                                        row,
                                        column
                                );

                        setHorizontalAlignment(SwingConstants.CENTER);
                        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

                        String data = table.getValueAt(row, 3).toString();
                        String hora = table.getValueAt(row, 4).toString();
                        String status = table.getValueAt(row, 5).toString();

                        if (isSelected) {
                            c.setBackground(new Color(166, 43, 63));
                            c.setForeground(Color.WHITE);
                            setFont(new Font("Segoe UI", Font.BOLD, 16));
                            return c;
                        }

                        if (agendamentoAtrasado(data, hora, status)) {
                            c.setBackground(new Color(255, 230, 120));
                            c.setForeground(new Color(130, 70, 0));
                            setFont(new Font("Segoe UI", Font.BOLD, 16));
                            return c;
                        }

                        c.setBackground(
                                row % 2 == 0
                                        ? new Color(250, 250, 250)
                                        : new Color(238, 238, 238)
                        );

                        c.setForeground(new Color(35, 35, 35));

                        if (column == 5) {

                            if (status.equals("Agendado")) {
                                c.setBackground(new Color(255, 244, 190));
                                c.setForeground(new Color(120, 85, 0));
                            } else if (status.equals("Concluído")) {
                                c.setBackground(new Color(210, 245, 220));
                                c.setForeground(new Color(20, 110, 55));
                            } else if (status.equals("Cancelado")) {
                                c.setBackground(new Color(255, 215, 215));
                                c.setForeground(new Color(150, 35, 45));
                            }

                            setFont(new Font("Segoe UI", Font.BOLD, 15));

                        } else {

                            setFont(new Font("Segoe UI", Font.PLAIN, 16));

                        }

                        return c;
                    }
                }
        );

        JTableHeader header = tabela.getTableHeader();

        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setBackground(new Color(120, 25, 35));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 48));
        header.setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70)));
        scroll.getViewport().setBackground(new Color(235, 235, 235));

        return scroll;
    }

    private JPanel criarAreaInferior() {

        JPanel area = new JPanel(new BorderLayout());
        area.setOpaque(false);

        labelStatus = new JLabel("", SwingConstants.CENTER);
        labelStatus.setForeground(new Color(120, 255, 160));
        labelStatus.setFont(new Font("Segoe UI", Font.BOLD, 16));
        labelStatus.setPreferredSize(new Dimension(900, 35));

        area.add(labelStatus, BorderLayout.CENTER);

        return area;
    }

    private JFormattedTextField criarCampoData() {

        try {

            MaskFormatter mascara = new MaskFormatter("##/##/####");
            mascara.setPlaceholderCharacter('_');

            JFormattedTextField campo = new JFormattedTextField(mascara);

            campo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            campo.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            campo.setBackground(Color.WHITE);
            campo.setForeground(Color.BLACK);

            return campo;

        } catch (Exception e) {

            return new JFormattedTextField();

        }
    }

    private void preencherDataHoje() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        campoData.setText(LocalDate.now().format(formato));
    }

    private void buscarAgenda() {

        String data = campoData.getText();

        if (data.contains("_")) {
            mostrarStatus("Digite a data completa.", new Color(255, 130, 130));
            return;
        }

        modelo.setRowCount(0);

        AgendamentoController controller = new AgendamentoController();
        List<Agendamento> lista = controller.listarPorData(data);

        for (Agendamento a : lista) {
            modelo.addRow(
                    new Object[]{
                            a.getId(),
                            a.getCliente(),
                            a.getServico(),
                            a.getData(),
                            a.getHora(),
                            a.getStatus()
                    }
            );
        }

        mostrarStatus("Agenda atualizada.", new Color(120, 255, 160));
    }

    private boolean agendamentoAtrasado(String data, String hora, String status) {

        if (!status.equals("Agendado")) {
            return false;
        }

        try {

            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate dataAgendada = LocalDate.parse(data, formato);
            LocalTime horaAgendada = LocalTime.parse(hora);

            return dataAgendada.equals(LocalDate.now())
                    && horaAgendada.isBefore(LocalTime.now());

        } catch (Exception e) {

            return false;

        }
    }

    private int obterIdSelecionado() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            mostrarStatus("Selecione um agendamento.", new Color(255, 130, 130));
            return -1;
        }

        return (int) tabela.getValueAt(linha, 0);
    }

    private String obterStatusSelecionado() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            return "";
        }

        return tabela.getValueAt(linha, 5).toString();
    }

    private void concluirAgendamento() {

        int id = obterIdSelecionado();

        if (id == -1) {
            return;
        }

        String status = obterStatusSelecionado();

        if (status.equals("Concluído")) {
            mostrarStatus("Este agendamento já está concluído.", new Color(255, 130, 130));
            return;
        }

        if (status.equals("Cancelado")) {
            mostrarStatus("Não é possível concluir um agendamento cancelado.", new Color(255, 130, 130));
            return;
        }

        new AgendamentoController().concluir(id);

        buscarAgenda();

        mostrarStatus("Agendamento concluído com sucesso.", new Color(120, 255, 160));
    }

    private void cancelarAgendamento() {

        int id = obterIdSelecionado();

        if (id == -1) {
            return;
        }

        String status = obterStatusSelecionado();

        if (status.equals("Cancelado")) {
            mostrarStatus("Este agendamento já está cancelado.", new Color(255, 130, 130));
            return;
        }

        if (status.equals("Concluído")) {
            mostrarStatus("Não é possível cancelar um agendamento concluído.", new Color(255, 130, 130));
            return;
        }

        new AgendamentoController().cancelar(id);

        buscarAgenda();

        mostrarStatus("Agendamento cancelado com sucesso.", new Color(120, 255, 160));
    }

    private void mostrarStatus(String texto, Color cor) {

        labelStatus.setForeground(cor);
        labelStatus.setText(texto);

        Timer timer = new Timer(3000, e -> labelStatus.setText(""));
        timer.setRepeats(false);
        timer.start();
    }

    @Override
    public void dispose() {

        if (timerAgenda != null) {
            timerAgenda.stop();
        }

        super.dispose();
    }
}

