package br.com.barbershop.view;

import br.com.barbershop.controller.DashboardController;
import br.com.barbershop.controller.GraficoController;
import br.com.barbershop.util.BotaoArredondado;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardFrame extends JFrame {

    private KpiCard cardClientes;
    private KpiCard cardServicos;
    private KpiCard cardAgendamentosHoje;
    private KpiCard cardPendentes;
    private KpiCard cardReceitaHoje;
    private KpiCard cardProximoCliente;
    private KpiCard cardServicoMaisVendido;
    private KpiCard cardTaxaConclusao;

    private JPanel painelAtividades;
    private JPanel painelGrafico;

    private JLabel lblUltimaAtualizacao;
    private JLabel labelDataHora;

    private JButton btnPeriodoGrafico;
    private String periodoGrafico = "Semanal";

    private Timer timer;

    public DashboardFrame() {
        setTitle("Dashboard - Barbearia Rozendo");
        setIconImage(new ImageIcon(getClass().getResource("/icons/logo.png")).getImage());

        setSize(1366, 768);
        setMinimumSize(new Dimension(1200, 700));
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        setContentPane(criarTela());
        atualizarDashboard();

        timer = new Timer(30000, e -> atualizarDashboard());
        timer.start();

        setVisible(true);
    }

    private JPanel criarTela() {
        JPanel painel = new JPanel(new BorderLayout()) {

            Image imagem = new ImageIcon(getClass().getResource("/fundo-menu.png")).getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC
                );

                int larguraTela = getWidth();
                int alturaTela = getHeight();

                int larguraImagem = imagem.getWidth(this);
                int alturaImagem = imagem.getHeight(this);

                double escala = Math.max(
                        (double) larguraTela / larguraImagem,
                        (double) alturaTela / alturaImagem
                );

                int novaLargura = (int) (larguraImagem * escala);
                int novaAltura = (int) (alturaImagem * escala);

                int x = (larguraTela - novaLargura) / 2;
                int y = (alturaTela - novaAltura) / 2;

                g2.drawImage(imagem, x, y, novaLargura, novaAltura, this);

                g2.setColor(new Color(0, 0, 0, 125));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
            }
        };

        painel.add(criarTopo(), BorderLayout.NORTH);
        painel.add(criarConteudo(), BorderLayout.CENTER);
        painel.add(criarRodape(), BorderLayout.SOUTH);

        return painel;
    }

    private JPanel criarTopo() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(0, 0, 0, 90));
                g2.fillRoundRect(10, 8, getWidth() - 20, getHeight() - 8, 30, 30);

                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 8, 30, 30);

                g2.setColor(new Color(0, 0, 0, 135));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 8, 30, 30);

                g2.setColor(new Color(255, 255, 255, 65));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 10, 30, 30);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        header.setOpaque(false);
        header.setPreferredSize(new Dimension(1366, 95));
        header.setBorder(BorderFactory.createEmptyBorder(14, 35, 18, 35));

        JLabel titulo = new JLabel("Dashboard");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Gestão profissional da Barbearia Rozendo");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(new Color(220, 220, 220));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(subtitulo);

        labelDataHora = new JLabel("", SwingConstants.RIGHT);
        labelDataHora.setFont(new Font("Segoe UI", Font.BOLD, 14));
        labelDataHora.setForeground(Color.WHITE);

        header.add(textos, BorderLayout.WEST);
        header.add(labelDataHora, BorderLayout.EAST);

        atualizarDataHora();

        return header;
    }

    private JPanel criarConteudo() {
        JPanel conteudo = new JPanel(new GridBagLayout());
        conteudo.setOpaque(false);
        conteudo.setBorder(BorderFactory.createEmptyBorder(18, 35, 8, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;

        JPanel areaCards = criarCards();
        areaCards.setMinimumSize(new Dimension(1200, 260));
        areaCards.setPreferredSize(new Dimension(1200, 300));

        gbc.gridy = 0;
        gbc.weighty = 0.45;
        gbc.insets = new Insets(0, 0, 18, 0);
        conteudo.add(areaCards, gbc);

        JPanel areaInferior = new JPanel(new GridBagLayout());
        areaInferior.setOpaque(false);
        areaInferior.setMinimumSize(new Dimension(1200, 260));
        areaInferior.setPreferredSize(new Dimension(1200, 320));

        GridBagConstraints baixo = new GridBagConstraints();
        baixo.fill = GridBagConstraints.BOTH;
        baixo.weighty = 1;
        baixo.insets = new Insets(0, 0, 0, 18);

        baixo.gridx = 0;
        baixo.weightx = 1;
        areaInferior.add(criarPainelGrafico(), baixo);

        baixo.gridx = 1;
        baixo.weightx = 1;
        baixo.insets = new Insets(0, 0, 0, 0);
        areaInferior.add(criarAtividadesRecentes(), baixo);

        gbc.gridy = 1;
        gbc.weighty = 0.55;
        gbc.insets = new Insets(0, 0, 0, 0);
        conteudo.add(areaInferior, gbc);

        return conteudo;
    }

    private JPanel criarCards() {
        JPanel cards = new JPanel(new GridLayout(2, 4, 18, 18));
        cards.setOpaque(false);

        cardClientes = new KpiCard("Clientes Ativos", "0", "Base de clientes", "");
        cardServicos = new KpiCard("Agenda de Hoje", "0", "Atendimentos marcados", "");
        cardAgendamentosHoje = new KpiCard("Próximos Horários", "0", "Agendamentos futuros", "");
        cardPendentes = new KpiCard("Concluídos Hoje", "0", "Atendimentos finalizados", "");
        cardReceitaHoje = new KpiCard("Faturamento Hoje", "R$ 0,00", "Receita do dia", "");
        cardProximoCliente = new KpiCard("Próximo Atendimento", "Nenhum", "Cliente e horário", "");
        cardServicoMaisVendido = new KpiCard("Serviço Destaque", "Nenhum", "Mais realizado", "");
        cardTaxaConclusao = new KpiCard("Desempenho do Dia", "0%", "Taxa de conclusão", "");

        cards.add(cardClientes);
        cards.add(cardServicos);
        cards.add(cardAgendamentosHoje);
        cards.add(cardPendentes);
        cards.add(cardReceitaHoje);
        cards.add(cardProximoCliente);
        cards.add(cardServicoMaisVendido);
        cards.add(cardTaxaConclusao);

        return cards;
    }

    private JPanel criarPainelGrafico() {
        painelGrafico = criarPainelCard("");

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);

        JLabel titulo = new JLabel("Faturamento");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        titulo.setForeground(Color.WHITE);

        btnPeriodoGrafico = new BotaoArredondado("Semanal ▼");
        btnPeriodoGrafico.setPreferredSize(new Dimension(135, 38));
        btnPeriodoGrafico.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPopupMenu menuPeriodo = criarMenuPeriodo();

        btnPeriodoGrafico.addActionListener(e ->
                menuPeriodo.show(btnPeriodoGrafico, 0, btnPeriodoGrafico.getHeight())
        );

        topo.add(titulo, BorderLayout.WEST);
        topo.add(btnPeriodoGrafico, BorderLayout.EAST);

        painelGrafico.add(topo, BorderLayout.NORTH);

        atualizarGrafico();

        return painelGrafico;
    }

    private JPopupMenu criarMenuPeriodo() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(18, 18, 18));
        menu.setBorder(BorderFactory.createLineBorder(new Color(166, 43, 63), 1));

        JMenuItem semanal = criarItemMenuPeriodo("Semanal");
        JMenuItem mensal = criarItemMenuPeriodo("Mensal");

        semanal.addActionListener(e -> {
            periodoGrafico = "Semanal";
            btnPeriodoGrafico.setText("Semanal ▼");
            atualizarGrafico();
        });

        mensal.addActionListener(e -> {
            periodoGrafico = "Mensal";
            btnPeriodoGrafico.setText("Mensal ▼");
            atualizarGrafico();
        });

        menu.add(semanal);
        menu.add(mensal);

        return menu;
    }

    private JMenuItem criarItemMenuPeriodo(String texto) {
        JMenuItem item = new JMenuItem(texto);
        item.setFont(new Font("Segoe UI", Font.BOLD, 13));
        item.setForeground(Color.WHITE);
        item.setBackground(new Color(25, 25, 25));
        item.setOpaque(true);
        item.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        return item;
    }

    private JPanel criarAtividadesRecentes() {
        JPanel container = criarPainelCard("Atividades Recentes");

        painelAtividades = new JPanel(new GridLayout(5, 1, 0, 6));
        painelAtividades.setOpaque(false);

        container.add(painelAtividades, BorderLayout.CENTER);

        return container;
    }

    private JPanel criarPainelCard(String titulo) {
        JPanel painel = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(0, 0, 0, 90));
                g2.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 12, 28, 28);

                g2.setColor(new Color(0, 0, 0, 165));
                g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 28, 28);

                g2.setColor(new Color(255, 255, 255, 45));
                g2.drawRoundRect(0, 0, getWidth() - 9, getHeight() - 9, 28, 28);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        painel.setOpaque(false);
        painel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        if (titulo != null && !titulo.trim().isEmpty()) {
            JLabel labelTitulo = new JLabel(titulo);
            labelTitulo.setFont(new Font("Segoe UI", Font.BOLD, 19));
            labelTitulo.setForeground(Color.WHITE);
            painel.add(labelTitulo, BorderLayout.NORTH);
        }

        return painel;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 35, 20, 35));

        lblUltimaAtualizacao = new JLabel("Última atualização: --:--:--");
        lblUltimaAtualizacao.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUltimaAtualizacao.setForeground(new Color(180, 255, 190));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        botoes.setOpaque(false);

        JButton btnAtualizar = new BotaoArredondado("Atualizar");
        JButton btnFechar = new BotaoArredondado("Fechar");

        btnAtualizar.setPreferredSize(new Dimension(145, 48));
        btnFechar.setPreferredSize(new Dimension(145, 48));

        btnAtualizar.addActionListener(e -> atualizarDashboard());
        btnFechar.addActionListener(e -> dispose());

        botoes.add(btnAtualizar);
        botoes.add(btnFechar);

        rodape.add(lblUltimaAtualizacao, BorderLayout.WEST);
        rodape.add(botoes, BorderLayout.EAST);

        return rodape;
    }

    private void atualizarDashboard() {
        try {
            DashboardController controller = new DashboardController();

            cardClientes.setValor(String.valueOf(controller.contarClientes()));
            cardServicos.setValor(String.valueOf(controller.contarAgendamentosHoje()));
            cardAgendamentosHoje.setValor(String.valueOf(controller.contarAgendamentosPendentes()));
            cardPendentes.setValor(String.valueOf(controller.contarConcluidosHoje()));
            cardReceitaHoje.setValor(controller.calcularReceitaHoje());
            cardProximoCliente.setValor(formatarProximoCliente(controller.buscarProximoCliente()));
            cardServicoMaisVendido.setValor(controller.buscarServicoMaisVendido());
            cardTaxaConclusao.setValor(controller.calcularTaxaConclusaoHoje());

            carregarAtividadesRecentes(controller.listarAtividadesRecentes());
            atualizarGrafico();
            atualizarDataHora();
            atualizarRodape();

        } catch (RuntimeException e) {
            if (lblUltimaAtualizacao != null) {
                lblUltimaAtualizacao.setForeground(new Color(255, 120, 120));
                lblUltimaAtualizacao.setText(e.getMessage());
            }
        }
    }

    private String formatarProximoCliente(String valor) {
        if (valor == null || valor.equalsIgnoreCase("Nenhum")) {
            return "Nenhum";
        }

        String[] dados = valor.split(" - ");

        if (dados.length == 3) {
            return "<center>"
                    + dados[0]
                    + "<br>"
                    + dados[1]
                    + "<br>"
                    + dados[2]
                    + "</center>";
        }

        return valor.replace(" - ", "<br>");
    }

    private void atualizarRodape() {
        if (lblUltimaAtualizacao == null) {
            return;
        }

        lblUltimaAtualizacao.setForeground(new Color(180, 255, 190));

        LocalDateTime agora = LocalDateTime.now();

        lblUltimaAtualizacao.setText(
                "Última atualização: "
                        + agora.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        );
    }

    private void atualizarDataHora() {
        if (labelDataHora == null) {
            return;
        }

        LocalDateTime agora = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm:ss");
        labelDataHora.setText(agora.format(formatter));
    }

    private void atualizarGrafico() {
        if (painelGrafico == null) {
            return;
        }

        for (Component c : painelGrafico.getComponents()) {
            if (c instanceof ChartPanel) {
                painelGrafico.remove(c);
            }
        }

        GraficoController controller = new GraficoController();

        Map<String, Double> dados;

        if (periodoGrafico.equals("Mensal")) {
            dados = controller.receitaMensal();
        } else {
            dados = controller.receitaSemanal();
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (String item : dados.keySet()) {
            dataset.addValue(dados.get(item), "Faturamento", item);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "",
                "",
                "",
                dataset
        );

        chart.setBackgroundPaint(new Color(0, 0, 0, 0));
        chart.removeLegend();

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(0, 0, 0, 40));
        plot.setDomainGridlinesVisible(false);
        plot.setRangeGridlinePaint(new Color(90, 90, 90, 120));
        plot.setOutlineVisible(false);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(166, 43, 63));
        renderer.setShadowVisible(false);
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setDrawBarOutline(false);
        renderer.setMaximumBarWidth(0.18);
        renderer.setItemMargin(0.08);

        NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

        renderer.setBaseItemLabelsVisible(true);
        renderer.setBaseItemLabelGenerator(
                new StandardCategoryItemLabelGenerator(
                        "{2}",
                        formatoMoeda
                )
        );
        renderer.setBaseItemLabelPaint(Color.WHITE);

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setTickLabelPaint(new Color(230, 230, 230));
        rangeAxis.setLabelPaint(Color.WHITE);
        rangeAxis.setUpperMargin(0.18);
        rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelPaint(new Color(230, 230, 230));
        domainAxis.setLabelPaint(Color.WHITE);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setOpaque(false);
        chartPanel.setBackground(new Color(0, 0, 0, 0));
        chartPanel.setMouseWheelEnabled(false);

        painelGrafico.add(chartPanel, BorderLayout.CENTER);
        painelGrafico.revalidate();
        painelGrafico.repaint();
    }

    private void carregarAtividadesRecentes(List<String> atividades) {
        painelAtividades.removeAll();

        if (atividades == null || atividades.isEmpty()) {
            painelAtividades.add(criarLinhaAtividade("Nenhuma atividade recente encontrada."));
        } else {
            for (String atividade : atividades) {
                painelAtividades.add(criarLinhaAtividade(atividade));
            }
        }

        painelAtividades.revalidate();
        painelAtividades.repaint();
    }

    private JLabel criarLinhaAtividade(String texto) {
        JLabel linha = new JLabel("  " + texto);
        linha.setOpaque(true);
        linha.setBackground(new Color(255, 255, 255, 20));
        linha.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        linha.setForeground(new Color(235, 235, 235));
        linha.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return linha;
    }

    @Override
    public void dispose() {
        if (timer != null) {
            timer.stop();
        }

        super.dispose();
    }

    private static class KpiCard extends JPanel {

        private final JLabel tituloLabel;
        private final JLabel valorLabel;

        public KpiCard(String titulo, String valor, String descricao, String icone) {
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

            JPanel textos = new JPanel(new GridLayout(3, 1, 0, 10));
            textos.setOpaque(false);

            tituloLabel = new JLabel(titulo);
            tituloLabel.setHorizontalAlignment(SwingConstants.CENTER);
            tituloLabel.setForeground(Color.WHITE);
            tituloLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

            valorLabel = new JLabel("<html><center>" + valor + "</center></html>");
            valorLabel.setHorizontalAlignment(SwingConstants.CENTER);
            valorLabel.setForeground(Color.WHITE);
            valorLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));

            JLabel descricaoLabel = new JLabel(descricao);
            descricaoLabel.setHorizontalAlignment(SwingConstants.CENTER);
            descricaoLabel.setForeground(new Color(215, 215, 215));
            descricaoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

            textos.add(tituloLabel);
            textos.add(valorLabel);
            textos.add(descricaoLabel);

            add(textos, BorderLayout.CENTER);
        }

        public void setValor(String valor) {
            valorLabel.setForeground(Color.WHITE);
            valorLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));

            if (tituloLabel.getText().equals("Faturamento Hoje")) {
                valorLabel.setForeground(new Color(80, 220, 120));
                valorLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
            }

            if (tituloLabel.getText().equals("Desempenho do Dia")) {
                valorLabel.setForeground(new Color(90, 170, 255));
            }

            if (tituloLabel.getText().equals("Próximo Atendimento")
                    || tituloLabel.getText().equals("Serviço Destaque")) {
                valorLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
            }

            if (valor == null || valor.trim().isEmpty()) {
                valorLabel.setText("<html><center>Nenhum</center></html>");
            } else if (valor.trim().startsWith("<html>")) {
                valorLabel.setText(valor);
            } else {
                valorLabel.setText("<html><center>" + valor + "</center></html>");
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(new Color(0, 0, 0, 85));
            g2.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 12, 26, 26);

            g2.setColor(new Color(0, 0, 0, 165));
            g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 26, 26);

            g2.setColor(new Color(166, 43, 63, 220));
            g2.fillRoundRect(0, getHeight() - 16, getWidth() - 8, 5, 8, 8);

            g2.setColor(new Color(255, 255, 255, 45));
            g2.drawRoundRect(0, 0, getWidth() - 9, getHeight() - 9, 26, 26);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}