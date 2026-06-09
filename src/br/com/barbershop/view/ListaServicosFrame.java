package br.com.barbershop.view;

import br.com.barbershop.controller.ServicoController;
import br.com.barbershop.model.Servico;
import br.com.barbershop.util.BotaoArredondado;
import br.com.barbershop.util.CampoArredondado;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class ListaServicosFrame extends JFrame {

    private JTable tabela;
    private DefaultTableModel modelo;
    private CampoArredondado campoBusca;
    private JLabel labelResumo;
    private JLabel labelSelecionado;
    private JLabel labelStatus;

    public ListaServicosFrame() {
        setTitle("Lista de Serviços");
        setIconImage(
                new ImageIcon(
                        getClass().getResource("/icons/logo.png")
                ).getImage()
        );
        setSize(950, 600);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(new Color(25, 25, 25));
        painel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel box = criarBoxPrincipal();

        JLabel titulo = new JLabel("Lista de Serviços", SwingConstants.CENTER);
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

        campoBusca = new CampoArredondado("Buscar serviço pelo nome");
        campoBusca.setPreferredSize(new Dimension(340, 38));
        campoBusca.setMargin(new Insets(0, 12, 0, 12));

        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                buscarServico();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                buscarServico();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                buscarServico();
            }
        });

        JButton btnBuscar = new BotaoArredondado("Buscar");
        JButton btnAtualizar = new BotaoArredondado("Atualizar");
        JButton btnFechar = new BotaoArredondado("Fechar");

        btnBuscar.setPreferredSize(new Dimension(100, 38));
        btnAtualizar.setPreferredSize(new Dimension(115, 38));
        btnFechar.setPreferredSize(new Dimension(95, 38));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filtros.setOpaque(false);
        filtros.add(campoBusca);
        filtros.add(btnBuscar);
        filtros.add(btnAtualizar);

        JPanel fechar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        fechar.setOpaque(false);
        fechar.add(btnFechar);

        JPanel linhaFiltros = new JPanel(new BorderLayout());
        linhaFiltros.setOpaque(false);
        linhaFiltros.add(filtros, BorderLayout.CENTER);
        linhaFiltros.add(fechar, BorderLayout.EAST);

        labelResumo = new JLabel("Total de serviços: 0");
        labelResumo.setForeground(Color.WHITE);
        labelResumo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        painelTopo.add(linhaFiltros, BorderLayout.CENTER);
        painelTopo.add(labelResumo, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> buscarServico());

        btnAtualizar.addActionListener(e -> {
            carregarTabela();
            mostrarStatusSucesso("Lista atualizada.");
        });

        btnFechar.addActionListener(e -> dispose());

        configurarAtalhos(btnBuscar);

        return painelTopo;
    }

    private JScrollPane criarTabela() {
        modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Nome");
        modelo.addColumn("Preço");
        modelo.addColumn("Duração");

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
        tabela.getColumnModel().getColumn(1).setPreferredWidth(260);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(140);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(140);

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
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                if (isSelected) {
                    c.setBackground(new Color(166, 43, 63));
                    c.setForeground(Color.WHITE);
                    return c;
                }

                c.setBackground(row % 2 == 0 ? new Color(250, 250, 250) : new Color(238, 238, 238));
                c.setForeground(new Color(35, 35, 35));

                if (column == 2) {
                    setFont(new Font("Segoe UI", Font.BOLD, 14));
                    c.setForeground(new Color(25, 110, 60));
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
                    editarServico();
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

        JPanel painelMensagens = new JPanel(new GridLayout(2, 1, 0, 6));
        painelMensagens.setOpaque(false);
        painelMensagens.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        painelMensagens.add(labelSelecionado);
        painelMensagens.add(labelStatus);

        areaInferior.add(painelMensagens, BorderLayout.CENTER);

        return areaInferior;
    }

    private JPanel criarPainelBotoes() {
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 5));
        painelBotoes.setOpaque(false);
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnEditar = new BotaoArredondado("Editar");
        JButton btnExcluir = new BotaoArredondado("Excluir");
        JButton btnLimpar = new BotaoArredondado("Limpar Busca");

        btnEditar.setPreferredSize(new Dimension(120, 40));
        btnExcluir.setPreferredSize(new Dimension(120, 40));
        btnLimpar.setPreferredSize(new Dimension(140, 40));

        btnEditar.addActionListener(e -> editarServico());
        btnExcluir.addActionListener(e -> excluirServico());
        btnLimpar.addActionListener(e -> limparBusca());

        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnLimpar);

        return painelBotoes;
    }

    private void criarMenuContexto() {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem editar = new JMenuItem("Editar");
        JMenuItem excluir = new JMenuItem("Excluir");

        editar.addActionListener(e -> editarServico());
        excluir.addActionListener(e -> excluirServico());

        menu.add(editar);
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

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F5"), "atualizar");

        root.getActionMap().put("atualizar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                carregarTabela();
                mostrarStatusSucesso("Lista atualizada.");
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "fechar");

        root.getActionMap().put("fechar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("DELETE"), "excluir");

        root.getActionMap().put("excluir", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                excluirServico();
            }
        });
    }

    private void carregarTabela() {
        modelo.setRowCount(0);

        ServicoController controller = new ServicoController();
        List<Servico> lista = controller.listar();

        preencherTabela(lista);
    }

    private void preencherTabela(List<Servico> lista) {
        modelo.setRowCount(0);

        for (Servico s : lista) {
            modelo.addRow(new Object[]{
                    s.getId(),
                    s.getNome(),
                    "R$ " + String.format("%.2f", s.getPreco()),
                    s.getDuracao() + " min"
            });
        }

        atualizarResumo();
        atualizarSelecionado();
    }

    private void buscarServico() {
        if (modelo == null || campoBusca == null) {
            return;
        }

        String busca = campoBusca.getText().trim().toLowerCase();

        if (busca.isEmpty() || busca.equals("buscar serviço pelo nome")) {
            carregarTabela();
            return;
        }

        modelo.setRowCount(0);

        ServicoController controller = new ServicoController();
        List<Servico> lista = controller.listar();

        for (Servico s : lista) {
            if (s.getNome().toLowerCase().contains(busca)) {
                modelo.addRow(new Object[]{
                        s.getId(),
                        s.getNome(),
                        "R$ " + String.format("%.2f", s.getPreco()),
                        s.getDuracao() + " min"
                });
            }
        }

        atualizarResumo();
        atualizarSelecionado();
    }

    private void atualizarResumo() {
        if (labelResumo == null || modelo == null) {
            return;
        }

        labelResumo.setText("Total de serviços: " + modelo.getRowCount());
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

        String nome = tabela.getValueAt(linha, 1).toString();
        String preco = tabela.getValueAt(linha, 2).toString();

        labelSelecionado.setText("Serviço selecionado: " + nome + " - " + preco);
    }

    private int obterIdSelecionado() {
        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            mostrarStatusErro("Selecione um serviço.");
            return -1;
        }

        return (int) tabela.getValueAt(linha, 0);
    }

    private void editarServico() {
        int id = obterIdSelecionado();

        if (id == -1) {
            return;
        }

        int linha = tabela.getSelectedRow();

        String precoTexto = tabela.getValueAt(linha, 2).toString()
                .replace("R$", "")
                .trim()
                .replace(",", ".");

        String duracaoTexto = tabela.getValueAt(linha, 3).toString()
                .replace("min", "")
                .trim();

        JTextField campoNome = criarCampoDialogo(tabela.getValueAt(linha, 1).toString());
        JTextField campoPreco = criarCampoDialogo(precoTexto);
        JTextField campoDuracao = criarCampoDialogo(duracaoTexto);

        if (mostrarDialogoEditar(campoNome, campoPreco, campoDuracao)) {
            try {
                new ServicoController().atualizar(
                        id,
                        campoNome.getText().trim(),
                        campoPreco.getText().trim(),
                        campoDuracao.getText().trim()
                );

                carregarTabela();
                mostrarStatusSucesso("Serviço atualizado com sucesso.");

            } catch (RuntimeException e) {
                mostrarStatusErro(e.getMessage());
            }
        }
    }

    private JTextField criarCampoDialogo(String texto) {
        JTextField campo = new JTextField(texto);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return campo;
    }

    private boolean mostrarDialogoEditar(JTextField campoNome, JTextField campoPreco, JTextField campoDuracao) {
        final boolean[] confirmado = {false};

        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setSize(430, 330);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(0, 0, 0, 0));

        JPanel painel = criarPainelDialogo();

        JLabel titulo = new JLabel("Editar Serviço", SwingConstants.CENTER);
        titulo.setBounds(0, 25, 430, 30);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        JLabel lblNome = criarLabelDialogo("Nome:");
        JLabel lblPreco = criarLabelDialogo("Preço:");
        JLabel lblDuracao = criarLabelDialogo("Duração:");

        lblNome.setBounds(45, 75, 100, 25);
        campoNome.setBounds(145, 75, 230, 32);

        lblPreco.setBounds(45, 120, 100, 25);
        campoPreco.setBounds(145, 120, 230, 32);

        lblDuracao.setBounds(45, 165, 100, 25);
        campoDuracao.setBounds(145, 165, 230, 32);

        JButton btnSalvar = new BotaoArredondado("Salvar");
        btnSalvar.setBounds(95, 235, 110, 38);

        JButton btnCancelar = new BotaoArredondado("Cancelar");
        btnCancelar.setBounds(225, 235, 110, 38);

        btnSalvar.addActionListener(e -> {
            if (campoNome.getText().trim().isEmpty()) {
                mostrarStatusErro("O nome do serviço é obrigatório.");
                return;
            }

            if (campoPreco.getText().trim().isEmpty()) {
                mostrarStatusErro("O preço do serviço é obrigatório.");
                return;
            }

            if (campoDuracao.getText().trim().isEmpty()) {
                mostrarStatusErro("A duração do serviço é obrigatória.");
                return;
            }

            confirmado[0] = true;
            dialog.dispose();
        });

        btnCancelar.addActionListener(e -> {
            confirmado[0] = false;
            dialog.dispose();
        });

        painel.add(titulo);
        painel.add(lblNome);
        painel.add(campoNome);
        painel.add(lblPreco);
        painel.add(campoPreco);
        painel.add(lblDuracao);
        painel.add(campoDuracao);
        painel.add(btnSalvar);
        painel.add(btnCancelar);

        dialog.setContentPane(painel);
        dialog.setVisible(true);

        return confirmado[0];
    }

    private JLabel criarLabelDialogo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        return label;
    }

    private void excluirServico() {
        int id = obterIdSelecionado();

        if (id == -1) {
            return;
        }

        if (confirmarAcao("Excluir serviço", "Deseja excluir este serviço?")) {
            try {
                new ServicoController().excluir(id);

                carregarTabela();
                mostrarStatusSucesso("Serviço excluído com sucesso.");

            } catch (RuntimeException e) {
                mostrarStatusErro(e.getMessage());
            }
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

    private JPanel criarPainelDialogo() {
        JPanel painel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(0, 0, 0, 220));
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

    private void limparBusca() {
        campoBusca.setText("");
        carregarTabela();
        tabela.clearSelection();

        if (labelSelecionado != null) {
            labelSelecionado.setText("");
        }

        mostrarStatusSucesso("Busca limpa com sucesso.");
    }
}