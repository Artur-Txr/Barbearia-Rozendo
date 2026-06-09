package br.com.barbershop.view;

import br.com.barbershop.controller.AgendamentoController;
import br.com.barbershop.model.Agendamento;
import br.com.barbershop.util.BotaoArredondado;
import br.com.barbershop.util.CampoArredondado;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;

public class ListaAgendamentosFrame extends JFrame {

    private JTable tabela;
    private DefaultTableModel modelo;
    private CampoArredondado campoBusca;
    private JComboBox<String> comboStatus;
    private JLabel labelResumo;
    private JLabel labelSelecionado;
    private JLabel labelStatus;
    private Timer timerAgenda;

    public ListaAgendamentosFrame() {
        setTitle("Lista de Agendamentos");
        setIconImage(
                new ImageIcon(
                        getClass().getResource("/icons/logo.png")
                ).getImage()
        );
        setSize(1050, 650);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(new Color(25, 25, 25));
        painel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel box = criarBoxPrincipal();

        JLabel titulo = new JLabel("Lista de Agendamentos", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titulo.setForeground(Color.WHITE);

        JPanel cabecalho = new JPanel(new BorderLayout(0, 12));
        cabecalho.setOpaque(false);
        cabecalho.add(titulo, BorderLayout.NORTH);
        cabecalho.add(criarPainelTopo(), BorderLayout.CENTER);

        box.add(cabecalho, BorderLayout.NORTH);
        box.add(criarTabela(), BorderLayout.CENTER);
        box.add(criarAreaInferior(), BorderLayout.SOUTH);

        painel.add(box, BorderLayout.CENTER);
        add(painel);

        carregarTabela();

        timerAgenda = new Timer(10000, e -> tabela.repaint());
        timerAgenda.start();

        setVisible(true);
    }

    private JPanel criarBoxPrincipal() {
        JPanel box = new JPanel(new BorderLayout(15, 15)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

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
        box.setBorder(BorderFactory.createEmptyBorder(25, 30, 30, 35));

        return box;
    }

    private JPanel criarPainelTopo() {
        JPanel painelTopo = new JPanel(new BorderLayout(12, 8));
        painelTopo.setOpaque(false);

        campoBusca = new CampoArredondado("Buscar pelo nome do cliente");
        campoBusca.setPreferredSize(new Dimension(320, 38));
        campoBusca.setMargin(new Insets(0, 12, 0, 12));

        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aplicarFiltros();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aplicarFiltros();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aplicarFiltros();
            }
        });

        comboStatus = new JComboBox<>(new String[]{
                "Todos",
                "Agendado",
                "Concluído",
                "Cancelado"
        });

        estilizarCombo(comboStatus);
        comboStatus.setPreferredSize(new Dimension(150, 38));

        JButton btnBuscar = new BotaoArredondado("Buscar");
        JButton btnAtualizar = new BotaoArredondado("Atualizar");
        JButton btnFechar = new BotaoArredondado("Fechar");

        btnBuscar.setPreferredSize(new Dimension(100, 38));
        btnAtualizar.setPreferredSize(new Dimension(115, 38));
        btnFechar.setPreferredSize(new Dimension(95, 38));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filtros.setOpaque(false);
        filtros.add(campoBusca);
        filtros.add(comboStatus);
        filtros.add(btnBuscar);
        filtros.add(btnAtualizar);

        JPanel fechar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        fechar.setOpaque(false);
        fechar.add(btnFechar);

        JPanel linhaFiltros = new JPanel(new BorderLayout());
        linhaFiltros.setOpaque(false);
        linhaFiltros.add(filtros, BorderLayout.CENTER);
        linhaFiltros.add(fechar, BorderLayout.EAST);

        labelResumo = new JLabel("Total: 0   |   Agendados: 0   |   Concluídos: 0   |   Cancelados: 0");
        labelResumo.setForeground(Color.WHITE);
        labelResumo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        painelTopo.add(linhaFiltros, BorderLayout.CENTER);
        painelTopo.add(labelResumo, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> aplicarFiltros());
        comboStatus.addActionListener(e -> aplicarFiltros());

        btnAtualizar.addActionListener(e -> {
            carregarTabela();
            tabela.repaint();
            mostrarStatusSucesso("Lista atualizada.");
        });

        btnFechar.addActionListener(e -> dispose());

        configurarAtalhos(btnBuscar);

        return painelTopo;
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
        tabela.setRowHeight(36);
        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabela.setSelectionBackground(new Color(166, 43, 63));
        tabela.setSelectionForeground(Color.WHITE);
        tabela.setGridColor(new Color(210, 210, 210));
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setIntercellSpacing(new Dimension(0, 1));
        tabela.setBackground(new Color(245, 245, 245));
        tabela.setForeground(new Color(30, 30, 30));
        tabela.setFillsViewportHeight(true);

        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(120);

        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {
                Component c = super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                );

                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                String data = table.getValueAt(row, 3).toString();
                String hora = table.getValueAt(row, 4).toString();
                String status = table.getValueAt(row, 5).toString();

                if (isSelected) {
                    c.setBackground(new Color(166, 43, 63));
                    c.setForeground(Color.WHITE);
                    return c;
                }

                if (agendamentoAtrasado(data, hora, status)) {
                    c.setBackground(new Color(255, 230, 120));
                    c.setForeground(new Color(130, 70, 0));
                    setFont(new Font("Segoe UI", Font.BOLD, 14));
                    return c;
                }

                c.setBackground(row % 2 == 0 ? new Color(250, 250, 250) : new Color(238, 238, 238));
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

                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else {
                    setFont(new Font("Segoe UI", Font.PLAIN, 14));
                }

                return c;
            }
        });

        JTableHeader header = tabela.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(120, 25, 35));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setReorderingAllowed(false);

        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() != -1) {
                    remarcarAgendamento();
                }
            }
        });

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarSelecionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70)));
        scroll.getViewport().setBackground(new Color(235, 235, 235));

        criarMenuContexto();

        return scroll;
    }

    private JPanel criarAreaInferior() {
        JPanel areaInferior = new JPanel(new BorderLayout(0, 8));
        areaInferior.setOpaque(false);

        areaInferior.add(criarPainelBotoes(), BorderLayout.NORTH);

        labelSelecionado = new JLabel("", SwingConstants.CENTER);
        labelSelecionado.setForeground(new Color(220, 220, 220));
        labelSelecionado.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        labelStatus = new JLabel("", SwingConstants.CENTER);
        labelStatus.setForeground(new Color(220, 220, 220));
        labelStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 6));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        info.add(criarLegendaStatus());
        info.add(labelSelecionado);
        info.add(labelStatus);

        areaInferior.add(info, BorderLayout.CENTER);

        return areaInferior;
    }

    private JPanel criarPainelBotoes() {
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 5));
        painelBotoes.setOpaque(false);
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnConcluir = new BotaoArredondado("Concluir");
        JButton btnCancelar = new BotaoArredondado("Cancelar");
        JButton btnExcluir = new BotaoArredondado("Excluir");
        JButton btnRemarcar = new BotaoArredondado("Remarcar");
        JButton btnLimpar = new BotaoArredondado("Limpar Filtro");

        btnConcluir.setPreferredSize(new Dimension(120, 40));
        btnCancelar.setPreferredSize(new Dimension(120, 40));
        btnExcluir.setPreferredSize(new Dimension(120, 40));
        btnRemarcar.setPreferredSize(new Dimension(120, 40));
        btnLimpar.setPreferredSize(new Dimension(140, 40));

        estilizarBotaoAcao(btnConcluir, new Color(45, 150, 85), new Color(60, 190, 110));
        estilizarBotaoAcao(btnCancelar, new Color(190, 115, 35), new Color(225, 145, 55));
        estilizarBotaoAcao(btnExcluir, new Color(150, 35, 45), new Color(210, 45, 60));
        estilizarBotaoAcao(btnRemarcar, new Color(55, 100, 180), new Color(75, 130, 220));
        estilizarBotaoAcao(btnLimpar, new Color(70, 70, 70), new Color(95, 95, 95));

        btnConcluir.addActionListener(e -> concluirAgendamento());
        btnCancelar.addActionListener(e -> cancelarAgendamento());
        btnExcluir.addActionListener(e -> excluirAgendamento());
        btnRemarcar.addActionListener(e -> remarcarAgendamento());
        btnLimpar.addActionListener(e -> limparFiltros());

        painelBotoes.add(btnConcluir);
        painelBotoes.add(btnCancelar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnRemarcar);
        painelBotoes.add(btnLimpar);

        return painelBotoes;
    }

    private void estilizarBotaoAcao(JButton botao, Color corBase, Color corHover) {
        botao.setBackground(corBase);
        botao.setForeground(Color.WHITE);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 13));
        botao.setFocusPainted(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));

        botao.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                botao.setBackground(corHover);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                botao.setBackground(corBase);
            }
        });
    }

    private JPanel criarLegendaStatus() {
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        legenda.setOpaque(false);

        legenda.add(criarItemLegenda("Agendado", new Color(255, 190, 90)));
        legenda.add(criarItemLegenda("Concluído", new Color(70, 200, 120)));
        legenda.add(criarItemLegenda("Cancelado", new Color(220, 70, 85)));
        legenda.add(criarItemLegenda("Atrasado", new Color(255, 230, 120)));

        return legenda;
    }

    private JLabel criarItemLegenda(String texto, Color cor) {
        JLabel label = new JLabel("● " + texto);
        label.setForeground(cor);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private void criarMenuContexto() {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem concluir = new JMenuItem("Concluir");
        JMenuItem cancelar = new JMenuItem("Cancelar");
        JMenuItem remarcar = new JMenuItem("Remarcar");
        JMenuItem excluir = new JMenuItem("Excluir");

        concluir.addActionListener(e -> concluirAgendamento());
        cancelar.addActionListener(e -> cancelarAgendamento());
        remarcar.addActionListener(e -> remarcarAgendamento());
        excluir.addActionListener(e -> excluirAgendamento());

        menu.add(concluir);
        menu.add(cancelar);
        menu.addSeparator();
        menu.add(remarcar);
        menu.addSeparator();
        menu.add(excluir);

        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                mostrarMenu(e);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                mostrarMenu(e);
            }

            private void mostrarMenu(java.awt.event.MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int linha = tabela.rowAtPoint(e.getPoint());

                    if (linha >= 0) {
                        tabela.setRowSelectionInterval(linha, linha);
                    }

                    menu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }

    private void configurarAtalhos(JButton btnBuscar) {
        JRootPane root = getRootPane();

        root.setDefaultButton(btnBuscar);

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("F5"),
                "atualizar"
        );

        root.getActionMap().put("atualizar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                carregarTabela();
                tabela.repaint();
                mostrarStatusSucesso("Lista atualizada.");
            }
        });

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
                KeyStroke.getKeyStroke("DELETE"),
                "excluir"
        );

        root.getActionMap().put("excluir", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                excluirAgendamento();
            }
        });
    }

    private void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setForeground(Color.BLACK);
        combo.setFocusable(false);
    }

    private void carregarTabela() {
        modelo.setRowCount(0);

        AgendamentoController controller = new AgendamentoController();
        List<Agendamento> lista = controller.listar();

        preencherTabela(lista);

        if (tabela != null) {
            tabela.repaint();
        }
    }

    private void preencherTabela(List<Agendamento> lista) {
        modelo.setRowCount(0);

        for (Agendamento a : lista) {
            modelo.addRow(new Object[]{
                    a.getId(),
                    a.getCliente(),
                    a.getServico(),
                    a.getData(),
                    a.getHora(),
                    a.getStatus()
            });
        }

        atualizarResumo();
        atualizarSelecionado();
    }

    private void aplicarFiltros() {
        if (modelo == null || comboStatus == null || campoBusca == null) {
            return;
        }

        String busca = campoBusca.getText().trim().toLowerCase();
        String statusSelecionado = comboStatus.getSelectedItem().toString();

        modelo.setRowCount(0);

        AgendamentoController controller = new AgendamentoController();
        List<Agendamento> lista = controller.listar();

        for (Agendamento a : lista) {
            boolean correspondeBusca =
                    busca.isEmpty()
                            || busca.equals("buscar pelo nome do cliente")
                            || a.getCliente().toLowerCase().contains(busca);

            boolean correspondeStatus =
                    statusSelecionado.equals("Todos")
                            || a.getStatus().equals(statusSelecionado);

            if (correspondeBusca && correspondeStatus) {
                modelo.addRow(new Object[]{
                        a.getId(),
                        a.getCliente(),
                        a.getServico(),
                        a.getData(),
                        a.getHora(),
                        a.getStatus()
                });
            }
        }

        atualizarResumo();
        atualizarSelecionado();
        tabela.repaint();
    }

    private void atualizarResumo() {
        if (labelResumo == null || modelo == null) {
            return;
        }

        int total = modelo.getRowCount();
        int agendados = 0;
        int concluidos = 0;
        int cancelados = 0;
        int atrasados = 0;

        for (int i = 0; i < modelo.getRowCount(); i++) {
            String data = modelo.getValueAt(i, 3).toString();
            String hora = modelo.getValueAt(i, 4).toString();
            String status = modelo.getValueAt(i, 5).toString();

            if (status.equals("Agendado")) {
                agendados++;
            } else if (status.equals("Concluído")) {
                concluidos++;
            } else if (status.equals("Cancelado")) {
                cancelados++;
            }

            if (agendamentoAtrasado(data, hora, status)) {
                atrasados++;
            }
        }

        labelResumo.setText(
                "Total: " + total +
                        "   |   Agendados: " + agendados +
                        "   |   Concluídos: " + concluidos +
                        "   |   Cancelados: " + cancelados +
                        "   |   Atrasados: " + atrasados
        );
    }

    private void atualizarSelecionado() {
        if (labelSelecionado == null || tabela == null) {
            return;
        }

        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            labelSelecionado.setText("");
            return;
        }

        String cliente = tabela.getValueAt(linha, 1).toString();
        String hora = tabela.getValueAt(linha, 4).toString();

        labelSelecionado.setText("Agendamento selecionado: " + cliente + " - " + hora);
    }

    private boolean agendamentoAtrasado(String data, String hora, String status) {
        if (!status.equals("Agendado")) {
            return false;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter
                    .ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

            LocalDate dataAgendada = LocalDate.parse(data, formatter);
            LocalTime horaAgendada = LocalTime.parse(hora);

            return dataAgendada.isEqual(LocalDate.now())
                    && horaAgendada.isBefore(LocalTime.now());

        } catch (Exception e) {
            return false;
        }
    }

    private int obterIdSelecionado() {
        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            mostrarStatusErro("Selecione um agendamento.");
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
            mostrarStatusErro("Este agendamento já está concluído.");
            return;
        }

        if (status.equals("Cancelado")) {
            mostrarStatusErro("Não é possível concluir um agendamento cancelado.");
            return;
        }

        if (!confirmarAcao("Concluir agendamento", "Deseja concluir este agendamento?")) {
            return;
        }

        new AgendamentoController().concluir(id);

        aplicarFiltros();
        mostrarStatusSucesso("Agendamento concluído com sucesso.");
    }

    private void cancelarAgendamento() {
        int id = obterIdSelecionado();

        if (id == -1) {
            return;
        }

        String status = obterStatusSelecionado();

        if (status.equals("Cancelado")) {
            mostrarStatusErro("Este agendamento já está cancelado.");
            return;
        }

        if (status.equals("Concluído")) {
            mostrarStatusErro("Não é possível cancelar um agendamento concluído.");
            return;
        }

        if (!confirmarAcao("Cancelar agendamento", "Deseja cancelar este agendamento?")) {
            return;
        }

        new AgendamentoController().cancelar(id);

        aplicarFiltros();
        mostrarStatusSucesso("Agendamento cancelado com sucesso.");
    }

    private void remarcarAgendamento() {
        int id = obterIdSelecionado();

        if (id == -1) {
            return;
        }

        String status = obterStatusSelecionado();

        if (status.equals("Concluído")) {
            mostrarStatusErro("Não é possível remarcar um agendamento concluído.");
            return;
        }

        if (status.equals("Cancelado")) {
            mostrarStatusErro("Não é possível remarcar um agendamento cancelado.");
            return;
        }

        new RemarcarAgendamentoFrame(id, () -> {
            aplicarFiltros();
            mostrarStatusSucesso("Agendamento remarcado com sucesso.");
        });
    }

    private void excluirAgendamento() {
        int id = obterIdSelecionado();

        if (id == -1) {
            return;
        }

        if (confirmarExclusao()) {
            new AgendamentoController().excluir(id);

            aplicarFiltros();
            mostrarStatusSucesso("Agendamento excluído com sucesso.");
        }
    }

    private boolean confirmarAcao(String titulo, String mensagem) {
        final boolean[] confirmado = {false};

        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setSize(380, 190);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(0, 0, 0, 0));

        JPanel painel = criarPainelDialogo();

        JLabel labelTitulo = new JLabel(titulo, SwingConstants.CENTER);
        labelTitulo.setBounds(0, 25, 380, 28);
        labelTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelTitulo.setForeground(Color.WHITE);

        JLabel labelMensagem = new JLabel(mensagem, SwingConstants.CENTER);
        labelMensagem.setBounds(20, 65, 340, 25);
        labelMensagem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        labelMensagem.setForeground(new Color(230, 230, 230));

        JButton btnSim = new BotaoArredondado("Sim");
        btnSim.setBounds(85, 115, 95, 38);

        JButton btnNao = new BotaoArredondado("Não");
        btnNao.setBounds(200, 115, 95, 38);

        btnSim.addActionListener(e -> {
            confirmado[0] = true;
            dialog.dispose();
        });

        btnNao.addActionListener(e -> {
            confirmado[0] = false;
            dialog.dispose();
        });

        painel.add(labelTitulo);
        painel.add(labelMensagem);
        painel.add(btnSim);
        painel.add(btnNao);

        dialog.setContentPane(painel);
        dialog.setVisible(true);

        return confirmado[0];
    }

    private boolean confirmarExclusao() {
        return confirmarAcao(
                "Excluir agendamento",
                "Deseja excluir este agendamento?"
        );
    }

    private JPanel criarPainelDialogo() {
        JPanel painel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(0, 0, 0, 210));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                g2.setColor(new Color(255, 255, 255, 60));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);

                g2.dispose();
            }
        };

        painel.setOpaque(false);
        return painel;
    }

    private void mostrarStatusSucesso(String texto) {
        mostrarStatus(texto, new Color(120, 255, 160));
    }

    private void mostrarStatusErro(String texto) {
        mostrarStatus(texto, new Color(255, 130, 130));
    }

    private void mostrarStatus(String texto, Color cor) {
        if (labelStatus == null) {
            return;
        }

        labelStatus.setForeground(cor);
        labelStatus.setText(texto);

        Timer timer = new Timer(3000, e -> labelStatus.setText(""));
        timer.setRepeats(false);
        timer.start();
    }

    private void limparFiltros() {
        campoBusca.setText("");
        comboStatus.setSelectedIndex(0);

        carregarTabela();
        tabela.clearSelection();

        if (labelSelecionado != null) {
            labelSelecionado.setText("");
        }

        mostrarStatusSucesso("Filtros removidos com sucesso.");
    }

    @Override
    public void dispose() {
        if (timerAgenda != null) {
            timerAgenda.stop();
        }

        super.dispose();
    }
}