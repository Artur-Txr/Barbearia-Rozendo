package br.com.barbershop.view;

import br.com.barbershop.controller.AgendamentoController;
import br.com.barbershop.model.Agendamento;
import br.com.barbershop.util.BotaoArredondado;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RelatorioFrame extends JFrame {

    private JTable tabela;
    private DefaultTableModel modelo;
    private JFormattedTextField campoData;
    private JLabel labelStatus;

    public RelatorioFrame() {
        setTitle("Relatório de Agendamentos");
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

        JLabel titulo = new JLabel("Relatório de Agendamentos", SwingConstants.CENTER);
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

        carregarTodos();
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
        labelData.setFont(new Font("Segoe UI", Font.BOLD, 16));
        labelData.setForeground(Color.WHITE);

        campoData = criarCampoData();
        campoData.setPreferredSize(new Dimension(150, 45));

        JButton btnFiltrar = new BotaoArredondado("Filtrar");
        JButton btnTodos = new BotaoArredondado("Mostrar Todos");
        JButton btnExportar = new BotaoArredondado("Exportar PDF");
        JButton btnFechar = new BotaoArredondado("Fechar");

        configurarBotao(btnFiltrar, 115, 45);
        configurarBotao(btnTodos, 160, 45);
        configurarBotao(btnExportar, 150, 45);
        configurarBotao(btnFechar, 115, 45);

        topo.add(labelData);
        topo.add(campoData);
        topo.add(btnFiltrar);
        topo.add(btnTodos);
        topo.add(btnExportar);
        topo.add(btnFechar);

        btnFiltrar.addActionListener(e -> filtrar());
        btnTodos.addActionListener(e -> carregarTodos());
        btnExportar.addActionListener(e -> exportarPDF());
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
        labelStatus.setFont(new Font("Segoe UI", Font.BOLD, 16));
        labelStatus.setForeground(new Color(220, 220, 220));
        labelStatus.setPreferredSize(new Dimension(900, 35));

        area.add(labelStatus, BorderLayout.CENTER);

        return area;
    }

    private JFormattedTextField criarCampoData() {
        try {
            MaskFormatter mascaraData = new MaskFormatter("##/##/####");
            mascaraData.setPlaceholderCharacter('_');

            JFormattedTextField campo = new JFormattedTextField(mascaraData);
            campo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            campo.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            campo.setBackground(Color.WHITE);
            campo.setForeground(Color.BLACK);

            return campo;

        } catch (Exception e) {
            return new JFormattedTextField();
        }
    }

    private void carregarTodos() {
        modelo.setRowCount(0);

        AgendamentoController controller = new AgendamentoController();
        List<Agendamento> lista = controller.listar();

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

        mostrarStatusSucesso("Todos os agendamentos foram carregados.");
    }

    private void filtrar() {
        String data = campoData.getText();

        if (data.contains("_")) {
            mostrarStatusErro("Digite a data completa.");
            return;
        }

        modelo.setRowCount(0);

        AgendamentoController controller = new AgendamentoController();
        List<Agendamento> lista = controller.listarPorData(data);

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

        mostrarStatusSucesso("Filtro aplicado com sucesso.");
    }

    private boolean agendamentoAtrasado(String data, String hora, String status) {
        if (!status.equals("Agendado")) {
            return false;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            LocalDate dataAgendada = LocalDate.parse(data, formatter);
            LocalTime horaAgendada = LocalTime.parse(hora);

            return dataAgendada.equals(LocalDate.now())
                    && horaAgendada.isBefore(LocalTime.now());

        } catch (Exception e) {
            return false;
        }
    }

    private void exportarPDF() {
        if (modelo.getRowCount() == 0) {
            mostrarStatusErro("Não há dados para exportar.");
            return;
        }

        try {
            Document documento = new Document();

            String nomeArquivo =
                    "relatorio_agendamentos_" +
                            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm")) +
                            ".pdf";

            PdfWriter.getInstance(documento, new FileOutputStream(nomeArquivo));

            documento.open();

            com.itextpdf.text.Font fonteTitulo =
                    new com.itextpdf.text.Font(
                            com.itextpdf.text.Font.FontFamily.HELVETICA,
                            20,
                            com.itextpdf.text.Font.BOLD
                    );

            com.itextpdf.text.Font fonteSubtitulo =
                    new com.itextpdf.text.Font(
                            com.itextpdf.text.Font.FontFamily.HELVETICA,
                            12,
                            com.itextpdf.text.Font.NORMAL
                    );

            com.itextpdf.text.Font fonteTexto =
                    new com.itextpdf.text.Font(
                            com.itextpdf.text.Font.FontFamily.HELVETICA,
                            11,
                            com.itextpdf.text.Font.NORMAL
                    );

            com.itextpdf.text.Font fonteRodape =
                    new com.itextpdf.text.Font(
                            com.itextpdf.text.Font.FontFamily.HELVETICA,
                            10,
                            com.itextpdf.text.Font.ITALIC
                    );

            Paragraph empresa = new Paragraph("BARBEARIA ROZENDO", fonteTitulo);
            empresa.setAlignment(Element.ALIGN_CENTER);
            documento.add(empresa);

            Paragraph subtitulo = new Paragraph("Relatório de Agendamentos", fonteSubtitulo);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(subtitulo);

            documento.add(new Paragraph(" "));

            documento.add(new Paragraph(
                    "Data de emissão: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    fonteTexto
            ));

            String filtroRelatorio;

            if (campoData.getText().contains("_")) {
                filtroRelatorio = "Filtro aplicado: Todos os agendamentos";
            } else {
                filtroRelatorio = "Filtro aplicado: " + campoData.getText();
            }

            documento.add(new Paragraph(filtroRelatorio, fonteTexto));
            documento.add(new Paragraph(" "));

            PdfPTable tabelaPDF = new PdfPTable(5);
            tabelaPDF.setWidthPercentage(100);
            tabelaPDF.setWidths(new float[]{3f, 3f, 2f, 1.5f, 2f});
            tabelaPDF.setSpacingBefore(10);
            tabelaPDF.setSpacingAfter(10);

            tabelaPDF.addCell(criarCelulaCabecalho("Cliente"));
            tabelaPDF.addCell(criarCelulaCabecalho("Serviço"));
            tabelaPDF.addCell(criarCelulaCabecalho("Data"));
            tabelaPDF.addCell(criarCelulaCabecalho("Hora"));
            tabelaPDF.addCell(criarCelulaCabecalho("Status"));

            for (int i = 0; i < modelo.getRowCount(); i++) {
                tabelaPDF.addCell(criarCelulaTexto(modelo.getValueAt(i, 1).toString()));
                tabelaPDF.addCell(criarCelulaTexto(modelo.getValueAt(i, 2).toString()));
                tabelaPDF.addCell(criarCelulaTexto(modelo.getValueAt(i, 3).toString()));
                tabelaPDF.addCell(criarCelulaTexto(modelo.getValueAt(i, 4).toString()));

                String data = modelo.getValueAt(i, 3).toString();
                String hora = modelo.getValueAt(i, 4).toString();
                String status = modelo.getValueAt(i, 5).toString();

                if (agendamentoAtrasado(data, hora, status)) {
                    tabelaPDF.addCell(criarCelulaStatus("Atrasado"));
                } else {
                    tabelaPDF.addCell(criarCelulaStatus(status));
                }
            }

            documento.add(tabelaPDF);

            documento.add(new Paragraph(" "));

            Paragraph rodape = new Paragraph(
                    "Sistema Barbearia Rozendo - Relatório gerado automaticamente.",
                    fonteRodape
            );

            rodape.setAlignment(Element.ALIGN_CENTER);
            documento.add(rodape);

            documento.close();

            mostrarStatusSucesso("PDF gerado: " + nomeArquivo);

        } catch (Exception e) {
            mostrarStatusErro("Erro ao gerar PDF.");
            e.printStackTrace();
        }
    }

    private PdfPCell criarCelulaCabecalho(String texto) {
        com.itextpdf.text.Font fonte =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA,
                        11,
                        com.itextpdf.text.Font.BOLD,
                        BaseColor.WHITE
                );

        PdfPCell celula = new PdfPCell(new Paragraph(texto, fonte));
        celula.setBackgroundColor(new BaseColor(120, 25, 35));
        celula.setPadding(8);
        celula.setHorizontalAlignment(Element.ALIGN_CENTER);

        return celula;
    }

    private PdfPCell criarCelulaTexto(String texto) {
        com.itextpdf.text.Font fonte =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA,
                        10,
                        com.itextpdf.text.Font.NORMAL,
                        BaseColor.BLACK
                );

        PdfPCell celula = new PdfPCell(new Paragraph(texto, fonte));
        celula.setPadding(7);
        celula.setHorizontalAlignment(Element.ALIGN_CENTER);

        return celula;
    }

    private PdfPCell criarCelulaStatus(String status) {
        PdfPCell celula = criarCelulaTexto(status);

        if (status.equalsIgnoreCase("Agendado")) {
            celula.setBackgroundColor(new BaseColor(255, 244, 190));
        } else if (status.equalsIgnoreCase("Concluído")) {
            celula.setBackgroundColor(new BaseColor(210, 245, 220));
        } else if (status.equalsIgnoreCase("Cancelado")) {
            celula.setBackgroundColor(new BaseColor(255, 215, 215));
        } else if (status.equalsIgnoreCase("Atrasado")) {
            celula.setBackgroundColor(new BaseColor(255, 230, 120));
        }

        return celula;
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
}