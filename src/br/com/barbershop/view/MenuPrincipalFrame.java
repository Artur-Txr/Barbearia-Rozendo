package br.com.barbershop.view;

import javax.swing.*;
import java.awt.*;

public class MenuPrincipalFrame extends JFrame {

    private BotaoMenu botaoAtivo;
    private JPopupMenu menuAberto;
    private BotaoMenu botaoMenuAberto;
    private Timer timerFecharMenuHover;

    private boolean menuClientesHoverAtivo = false;
    private boolean menuServicosHoverAtivo = false;
    private boolean menuAgendamentosHoverAtivo = false;

    public MenuPrincipalFrame() {
        setTitle("Barbearia Rozendo");
        setIconImage(
                new ImageIcon(
                        getClass().getResource("/icons/logo.png")
                ).getImage()
        );
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel painel = new JPanel() {
            Image imagem = new ImageIcon(getClass().getResource("/fundo-menu.png")).getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                int larguraTela = getWidth();
                int alturaTela = getHeight();

                int larguraImagem = imagem.getWidth(this);
                int alturaImagem = imagem.getHeight(this);

                double escala = Math.max((double) larguraTela / larguraImagem, (double) alturaTela / alturaImagem);

                int novaLargura = (int) (larguraImagem * escala);
                int novaAltura = (int) (alturaImagem * escala);

                int x = (larguraTela - novaLargura) / 2;
                int y = (alturaTela - novaAltura) / 2;

                g2.drawImage(imagem, x, y, novaLargura, novaAltura, this);
                g2.dispose();
            }
        };

        painel.setPreferredSize(new Dimension(1366, 768));
        painel.setMinimumSize(new Dimension(1200, 650));
        painel.setLayout(new BorderLayout());

        BotaoMenu btnClientes = criarBotao("Clientes ▼", "cliente.png");
        BotaoMenu btnServicos = criarBotao("Serviço ▼", "servico.png");
        BotaoMenu btnAgendamentos = criarBotao("Agendamentos ▼", "agendamento.png");
        BotaoMenu btnAgendaDia = criarBotao("Agenda do Dia", "agenda.png");
        BotaoMenu btnRelatorio = criarBotao("Relatório", "relatorio.png");
        BotaoMenu btnDashboard = criarBotao("Dashboard", "dashboard.png");
        BotaoMenu btnSair = criarBotaoSair("Sair", "sair.png");

        JPanel header = criarHeader(
                btnClientes,
                btnServicos,
                btnAgendamentos,
                btnAgendaDia,
                btnRelatorio,
                btnDashboard,
                btnSair
        );

        painel.add(header, BorderLayout.NORTH);

        configurarHoverClientes(btnClientes);
        configurarHoverServicos(btnServicos);
        configurarHoverAgendamentos(btnAgendamentos);

        btnClientes.addActionListener(e -> mostrarMenuClientes(btnClientes));
        btnServicos.addActionListener(e -> mostrarMenuServicos(btnServicos));
        btnAgendamentos.addActionListener(e -> mostrarMenuAgendamentos(btnAgendamentos));

        btnAgendaDia.addActionListener(e -> {
            limparAtivo();
            fecharMenuAberto();
            new AgendaDiaFrame();
        });

        btnRelatorio.addActionListener(e -> {
            limparAtivo();
            fecharMenuAberto();
            new RelatorioFrame();
        });

        btnDashboard.addActionListener(e -> {
            limparAtivo();
            fecharMenuAberto();
            new DashboardFrame();
        });

        btnSair.addActionListener(e -> confirmarSaida());

        setContentPane(painel);
        pack();
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1200, 650));
        setResizable(true);

        SwingUtilities.invokeLater(() -> new AgendaDiaFrame());

        setVisible(true);
    }

    private void configurarHoverClientes(BotaoMenu btnClientes) {
        btnClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                cancelarFechamentoHover();

                if (menuAberto != null && botaoMenuAberto == btnClientes) {
                    return;
                }

                mostrarMenuClientesPorHover(btnClientes);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                agendarFechamentoHover();
            }
        });
    }

    private void configurarHoverServicos(BotaoMenu btnServicos) {
        btnServicos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                cancelarFechamentoHover();

                if (menuAberto != null && botaoMenuAberto == btnServicos) {
                    return;
                }

                mostrarMenuServicosPorHover(btnServicos);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                agendarFechamentoHover();
            }
        });
    }

    private void configurarHoverAgendamentos(BotaoMenu btnAgendamentos) {
        btnAgendamentos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                cancelarFechamentoHover();

                if (menuAberto != null && botaoMenuAberto == btnAgendamentos) {
                    return;
                }

                mostrarMenuAgendamentosPorHover(btnAgendamentos);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                agendarFechamentoHover();
            }
        });
    }

    private void cancelarFechamentoHover() {
        if (timerFecharMenuHover != null && timerFecharMenuHover.isRunning()) {
            timerFecharMenuHover.stop();
        }
    }

    private void agendarFechamentoHover() {
        if (!menuClientesHoverAtivo && !menuServicosHoverAtivo && !menuAgendamentosHoverAtivo) {
            return;
        }

        cancelarFechamentoHover();

        timerFecharMenuHover = new Timer(260, e -> {
            if (mouseEstaSobreMenuOuBotao()) {
                return;
            }

            fecharMenuAberto();
            limparAtivo();

            menuClientesHoverAtivo = false;
            menuServicosHoverAtivo = false;
            menuAgendamentosHoverAtivo = false;

            timerFecharMenuHover.stop();
        });

        timerFecharMenuHover.start();
    }

    private boolean mouseEstaSobreMenuOuBotao() {
        if (menuAberto == null || botaoMenuAberto == null) {
            return false;
        }

        Point mouse = MouseInfo.getPointerInfo().getLocation();

        Rectangle areaBotao = new Rectangle(
                botaoMenuAberto.getLocationOnScreen(),
                botaoMenuAberto.getSize()
        );

        Rectangle areaMenu = new Rectangle(
                menuAberto.getLocationOnScreen(),
                menuAberto.getSize()
        );

        return areaBotao.contains(mouse) || areaMenu.contains(mouse);
    }

    private void fecharMenuAberto() {
        if (menuAberto != null) {
            menuAberto.setVisible(false);
            menuAberto = null;
            botaoMenuAberto = null;
        }

        menuClientesHoverAtivo = false;
        menuServicosHoverAtivo = false;
        menuAgendamentosHoverAtivo = false;
    }

    private boolean fecharMenuSeJaAberto(BotaoMenu botao) {
        if (menuAberto != null && botaoMenuAberto == botao) {
            menuAberto.setVisible(false);
            menuAberto = null;
            botaoMenuAberto = null;

            botao.setAtivo(false);
            botaoAtivo = null;

            menuClientesHoverAtivo = false;
            menuServicosHoverAtivo = false;
            menuAgendamentosHoverAtivo = false;

            return true;
        }

        if (menuAberto != null) {
            menuAberto.setVisible(false);
            menuAberto = null;
            botaoMenuAberto = null;
        }

        return false;
    }

    private JPanel criarHeader(
            BotaoMenu btnClientes,
            BotaoMenu btnServicos,
            BotaoMenu btnAgendamentos,
            BotaoMenu btnAgendaDia,
            BotaoMenu btnRelatorio,
            BotaoMenu btnDashboard,
            BotaoMenu btnSair
    ) {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(0, 0, 0, 90));
                g2.fillRoundRect(10, 8, getWidth() - 20, getHeight() - 8, 30, 30);

                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 8, 30, 30);

                g2.setColor(new Color(0, 0, 0, 115));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 8, 30, 30);

                g2.setColor(new Color(255, 255, 255, 65));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 10, 30, 30);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        header.setOpaque(false);
        header.setPreferredSize(new Dimension(1366, 92));

        JPanel areaEsquerda = new JPanel();
        areaEsquerda.setOpaque(false);
        areaEsquerda.setPreferredSize(new Dimension(20, 92));

        JPanel areaCentro = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 18));
        areaCentro.setOpaque(false);

        areaCentro.add(btnClientes);
        areaCentro.add(btnServicos);
        areaCentro.add(btnAgendamentos);
        areaCentro.add(btnAgendaDia);
        areaCentro.add(btnRelatorio);
        areaCentro.add(btnDashboard);

        JPanel areaDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 22, 18));
        areaDireita.setOpaque(false);
        areaDireita.setPreferredSize(new Dimension(150, 92));
        areaDireita.add(btnSair);

        header.add(areaEsquerda, BorderLayout.WEST);
        header.add(areaCentro, BorderLayout.CENTER);
        header.add(areaDireita, BorderLayout.EAST);

        return header;
    }

    private void confirmarSaida() {
        JDialog dialog = new JDialog(this, true);

        dialog.setSize(650, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        JPanel painel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradiente = new GradientPaint(
                        0, 0, new Color(10, 10, 10),
                        0, getHeight(), new Color(20, 20, 20)
                );

                g2.setPaint(gradiente);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 45, 45);

                g2.setColor(new Color(200, 30, 50));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 45, 45);
                g2.drawLine(90, 155, getWidth() - 90, 155);

                g2.dispose();
            }
        };

        painel.setOpaque(false);

        JLabel titulo = new JLabel("Deseja realmente sair?", SwingConstants.CENTER);
        titulo.setBounds(40, 70, 570, 55);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        titulo.setForeground(Color.WHITE);

        BotaoMenu btnNao = new BotaoMenu("Não");
        btnNao.setBounds(145, 215, 170, 60);
        configurarBotaoDialogo(btnNao, new Color(45, 45, 45), new Color(70, 70, 70));

        BotaoMenu btnSim = new BotaoMenu("Sim");
        btnSim.setBounds(335, 215, 170, 60);
        configurarBotaoDialogo(btnSim, new Color(140, 20, 35), new Color(220, 40, 60));

        btnNao.addActionListener(e -> dialog.dispose());

        btnSim.addActionListener(e -> {
            dialog.dispose();
            dispose();
            new LoginFrame();
        });

        painel.add(titulo);
        painel.add(btnNao);
        painel.add(btnSim);

        dialog.setContentPane(painel);
        dialog.getRootPane().setDefaultButton(btnSim);

        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dialog.setOpacity(0f);

        Dimension tamanhoFinal = new Dimension(650, 360);
        dialog.setSize(560, 300);
        dialog.setLocationRelativeTo(this);

        Timer animacao = new Timer(10, null);
        final float[] opacidade = {0f};

        animacao.addActionListener(e -> {
            opacidade[0] += 0.06f;

            int larguraAtual = dialog.getWidth();
            int alturaAtual = dialog.getHeight();

            if (larguraAtual < tamanhoFinal.width) {
                larguraAtual += 8;
            }

            if (alturaAtual < tamanhoFinal.height) {
                alturaAtual += 5;
            }

            dialog.setSize(larguraAtual, alturaAtual);
            dialog.setLocationRelativeTo(this);

            if (opacidade[0] >= 1f) {
                opacidade[0] = 1f;
                dialog.setSize(tamanhoFinal);
                animacao.stop();
            }

            dialog.setOpacity(opacidade[0]);
        });

        animacao.start();
        dialog.setVisible(true);
    }

    private void configurarBotaoDialogo(BotaoMenu botao, Color corBase, Color corHover) {
        botao.setFont(new Font("Segoe UI", Font.BOLD, 22));
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setContentAreaFilled(false);
        botao.setBorder(BorderFactory.createEmptyBorder());
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setCorBase(corBase);
        botao.setCorHover(corHover);
    }

    private BotaoMenu criarBotao(String texto, String iconeNome) {
        BotaoMenu botao = new BotaoMenu(texto);

        botao.setIcon(carregarIcone("/icons/" + iconeNome, 24, 24));
        botao.setPreferredSize(new Dimension(170, 52));
        botao.setFont(new Font("Segoe UI", Font.BOLD, 12));
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setContentAreaFilled(false);
        botao.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        botao.setHorizontalTextPosition(SwingConstants.RIGHT);
        botao.setIconTextGap(8);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return botao;
    }

    private BotaoMenu criarBotaoSair(String texto, String iconeNome) {
        BotaoMenu botao = criarBotao(texto, iconeNome);

        botao.setPreferredSize(new Dimension(120, 52));
        botao.setCorBase(new Color(120, 25, 35));
        botao.setCorHover(new Color(185, 35, 55));

        return botao;
    }

    private JPopupMenu criarPopupMenu(BotaoMenu botao) {
        JPopupMenu menu = new JPopupMenu() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(0, 0, 0, 95));
                g2.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 10, 25, 25);

                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 25, 25);

                g2.setColor(new Color(0, 0, 0, 135));
                g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 25, 25);

                g2.setColor(new Color(255, 255, 255, 65));
                g2.drawRoundRect(0, 0, getWidth() - 9, getHeight() - 9, 25, 25);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 12));

        menu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                cancelarFechamentoHover();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                agendarFechamentoHover();
            }
        });

        menu.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                marcarAtivo(botao);
                menuAberto = menu;
                botaoMenuAberto = botao;
            }

            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                if (menuAberto == menu) {
                    menuAberto = null;
                    botaoMenuAberto = null;
                }

                botao.setAtivo(false);

                if (botaoAtivo == botao) {
                    botaoAtivo = null;
                }

                menuClientesHoverAtivo = false;
                menuServicosHoverAtivo = false;
                menuAgendamentosHoverAtivo = false;
            }

            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
                if (menuAberto == menu) {
                    menuAberto = null;
                    botaoMenuAberto = null;
                }

                botao.setAtivo(false);

                if (botaoAtivo == botao) {
                    botaoAtivo = null;
                }

                menuClientesHoverAtivo = false;
                menuServicosHoverAtivo = false;
                menuAgendamentosHoverAtivo = false;
            }
        });

        return menu;
    }

    private JMenuItem criarItem(String texto, String iconeNome) {
        JMenuItem item = new JMenuItem(texto, carregarIcone("/icons/" + iconeNome, 24, 24)) {
            private int intensidadeHover = 0;
            private Timer timer;

            {
                setOpaque(false);
                setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

                timer = new Timer(12, e -> {
                    if (getModel().isRollover()) {
                        intensidadeHover = Math.min(100, intensidadeHover + 10);
                    } else {
                        intensidadeHover = Math.max(0, intensidadeHover - 10);
                    }

                    repaint();

                    if ((intensidadeHover == 0 && !getModel().isRollover())
                            || (intensidadeHover == 100 && getModel().isRollover())) {
                        timer.stop();
                    }
                });

                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        cancelarFechamentoHover();
                        timer.start();
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        agendarFechamentoHover();
                        timer.start();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int r = 166 - (intensidadeHover / 3);
                int gr = 43 - (intensidadeHover / 8);
                int b = 63 - (intensidadeHover / 8);

                g2.setColor(new Color(r, gr, b, 220));
                g2.fillRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 18, 18);

                if (intensidadeHover > 0) {
                    g2.setColor(new Color(255, 255, 255, intensidadeHover));
                    g2.drawRoundRect(5, 5, getWidth() - 11, getHeight() - 11, 18, 18);
                }

                g2.dispose();
                super.paintComponent(g);
            }
        };

        item.setFont(new Font("Segoe UI", Font.BOLD, 13));
        item.setForeground(Color.WHITE);
        item.setHorizontalTextPosition(SwingConstants.RIGHT);
        item.setIconTextGap(10);
        item.setPreferredSize(new Dimension(245, 50));

        return item;
    }

    private void mostrarMenuClientesPorHover(BotaoMenu botao) {
        if (menuAberto != null) {
            menuAberto.setVisible(false);
            menuAberto = null;
            botaoMenuAberto = null;
        }

        JPopupMenu menu = criarPopupMenu(botao);

        JMenuItem cadastrar = criarItem("Cadastrar Clientes", "cadastrar-cliente.png");
        JMenuItem listar = criarItem("Listar Clientes", "listar-cliente.png");

        cadastrar.addActionListener(e -> {
            fecharMenuAberto();
            new ClienteFrame();
        });

        listar.addActionListener(e -> {
            fecharMenuAberto();
            new ListaClientesFrame();
        });

        menu.add(cadastrar);
        menu.add(listar);

        menuClientesHoverAtivo = true;
        menuServicosHoverAtivo = false;
        menuAgendamentosHoverAtivo = false;

        menu.show(botao, 0, botao.getHeight() + 6);
    }

    private void mostrarMenuServicosPorHover(BotaoMenu botao) {
        if (menuAberto != null) {
            menuAberto.setVisible(false);
            menuAberto = null;
            botaoMenuAberto = null;
        }

        JPopupMenu menu = criarPopupMenu(botao);

        JMenuItem cadastrar = criarItem("Cadastrar Serviço", "cadastrar-servico.png");
        JMenuItem listar = criarItem("Listar Serviços", "listar-servico.png");

        cadastrar.addActionListener(e -> {
            fecharMenuAberto();
            new ServicoFrame();
        });

        listar.addActionListener(e -> {
            fecharMenuAberto();
            new ListaServicosFrame();
        });

        menu.add(cadastrar);
        menu.add(listar);

        menuClientesHoverAtivo = false;
        menuServicosHoverAtivo = true;
        menuAgendamentosHoverAtivo = false;

        menu.show(botao, 0, botao.getHeight() + 6);
    }

    private void mostrarMenuAgendamentosPorHover(BotaoMenu botao) {
        if (menuAberto != null) {
            menuAberto.setVisible(false);
            menuAberto = null;
            botaoMenuAberto = null;
        }

        JPopupMenu menu = criarPopupMenu(botao);

        JMenuItem novo = criarItem("Novo Agendamento", "novo-agendamento.png");
        JMenuItem listar = criarItem("Listar Agendamentos", "listar-agendamento.png");

        novo.addActionListener(e -> {
            fecharMenuAberto();
            new AgendamentoFrame();
        });

        listar.addActionListener(e -> {
            fecharMenuAberto();
            new ListaAgendamentosFrame();
        });

        menu.add(novo);
        menu.add(listar);

        menuClientesHoverAtivo = false;
        menuServicosHoverAtivo = false;
        menuAgendamentosHoverAtivo = true;

        menu.show(botao, 0, botao.getHeight() + 6);
    }

    private void mostrarMenuClientes(BotaoMenu botao) {
        if (fecharMenuSeJaAberto(botao)) {
            return;
        }

        mostrarMenuClientesPorHover(botao);
    }

    private void mostrarMenuServicos(BotaoMenu botao) {
        if (fecharMenuSeJaAberto(botao)) {
            return;
        }

        mostrarMenuServicosPorHover(botao);
    }

    private void mostrarMenuAgendamentos(BotaoMenu botao) {
        if (fecharMenuSeJaAberto(botao)) {
            return;
        }

        mostrarMenuAgendamentosPorHover(botao);
    }

    private void marcarAtivo(BotaoMenu botao) {
        if (botaoAtivo != null) {
            botaoAtivo.setAtivo(false);
        }

        botaoAtivo = botao;
        botao.setAtivo(true);
    }

    private void limparAtivo() {
        if (botaoAtivo != null) {
            botaoAtivo.setAtivo(false);
            botaoAtivo = null;
        }
    }

    private ImageIcon carregarIcone(String caminho, int largura, int altura) {
        java.net.URL url = getClass().getResource(caminho);

        if (url == null) {
            return null;
        }

        Image imagem = new ImageIcon(url).getImage();

        Image imagemRedimensionada = imagem.getScaledInstance(
                largura,
                altura,
                Image.SCALE_SMOOTH
        );

        return new ImageIcon(imagemRedimensionada);
    }

    private static class BotaoMenu extends JButton {

        private int intensidadeHover = 0;
        private boolean ativo = false;
        private Timer timer;

        private Color corBase = new Color(166, 43, 63);
        private Color corHover = new Color(210, 60, 85);

        public BotaoMenu(String texto) {
            super(texto);

            timer = new Timer(12, e -> {
                if (getModel().isRollover() || ativo) {
                    intensidadeHover = Math.min(100, intensidadeHover + 10);
                } else {
                    intensidadeHover = Math.max(0, intensidadeHover - 10);
                }

                repaint();

                if ((intensidadeHover == 0 && !getModel().isRollover() && !ativo)
                        || (intensidadeHover == 100 && (getModel().isRollover() || ativo))) {
                    timer.stop();
                }
            });

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    timer.start();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    timer.start();
                }
            });
        }

        public void setCorBase(Color corBase) {
            this.corBase = corBase;
        }

        public void setCorHover(Color corHover) {
            this.corHover = corHover;
        }

        public void setAtivo(boolean ativo) {
            this.ativo = ativo;
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int r = corBase.getRed()
                    + ((corHover.getRed() - corBase.getRed()) * intensidadeHover / 100);

            int gr = corBase.getGreen()
                    + ((corHover.getGreen() - corBase.getGreen()) * intensidadeHover / 100);

            int b = corBase.getBlue()
                    + ((corHover.getBlue() - corBase.getBlue()) * intensidadeHover / 100);

            g2.setColor(new Color(0, 0, 0, 55));
            g2.fillRoundRect(3, 4, getWidth() - 6, getHeight() - 4, 22, 22);

            g2.setColor(new Color(r, gr, b, 230));
            g2.fillRoundRect(0, 0, getWidth(), getHeight() - 3, 22, 22);

            if (intensidadeHover > 0 || ativo) {
                g2.setColor(new Color(255, 255, 255, 80));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 4, 22, 22);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}