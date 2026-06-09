package br.com.barbershop.view;

import br.com.barbershop.controller.LoginController;
import br.com.barbershop.util.BotaoArredondado;
import br.com.barbershop.util.CampoArredondado;
import br.com.barbershop.util.CheckBoxModerno;
import br.com.barbershop.util.SenhaArredondada;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

public class LoginFrame extends JFrame {

    private CampoArredondado campoUsuario;
    private SenhaArredondada campoSenha;
    private JLabel mensagemErro;
    private JPanel box;
    private CheckBoxModerno checkLembrar;

    private Preferences prefs =
            Preferences.userNodeForPackage(LoginFrame.class);

    private float opacidade = 0f;
    private int yFinal;

    public LoginFrame() {

        setTitle("Barbearia Rozendo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        aplicarIconeJanela();

        JPanel painel = new JPanel() {

            Image imagem = new ImageIcon(
                    getClass().getResource("/fundo-login.png")
            ).getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(imagem, 0, 0, 1200, 675, this);
            }
        };

        painel.setPreferredSize(new Dimension(1200, 675));
        painel.setLayout(null);

        box = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setComposite(
                        AlphaComposite.getInstance(
                                AlphaComposite.SRC_OVER,
                                opacidade
                        )
                );

                g2.setColor(new Color(0, 0, 0, 100));
                g2.fillRoundRect(10, 10, getWidth() - 20, getHeight() - 12, 35, 35);

                g2.setColor(new Color(255, 255, 255, 45));
                g2.fillRoundRect(0, 0, getWidth() - 10, getHeight() - 10, 35, 35);

                g2.setColor(new Color(0, 0, 0, 125));
                g2.fillRoundRect(0, 0, getWidth() - 10, getHeight() - 10, 35, 35);

                g2.setColor(new Color(255, 255, 255, 70));
                g2.drawRoundRect(0, 0, getWidth() - 11, getHeight() - 11, 35, 35);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        box.setOpaque(false);
        box.setLayout(null);

        int larguraTela = 1200;
        int alturaTela = 675;

        int larguraBox = 500;
        int alturaBox = 430;

        int x = 80;
        yFinal = (alturaTela - alturaBox) / 2;

        box.setBounds(x, yFinal + 40, larguraBox, alturaBox);

        JLabel titulo = new JLabel("Login", SwingConstants.CENTER);
        titulo.setBounds(0, 30, 500, 45);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titulo.setForeground(Color.WHITE);

        JLabel labelUser = new JLabel("Usuário:");
        labelUser.setBounds(75, 95, 320, 25);
        labelUser.setForeground(Color.WHITE);
        labelUser.setFont(new Font("Segoe UI", Font.BOLD, 18));

        campoUsuario = new CampoArredondado("Digite seu usuário");
        campoUsuario.setBounds(75, 125, 340, 48);
        campoUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoUsuario.setMargin(new Insets(0, 12, 0, 12));

        JLabel iconUser = new JLabel(
                carregarIcone("/icons/usuario.png", 32, 32)
        );
        iconUser.setBounds(30, 133, 32, 32);

        JLabel labelSenha = new JLabel("Senha:");
        labelSenha.setBounds(75, 190, 320, 25);
        labelSenha.setForeground(Color.WHITE);
        labelSenha.setFont(new Font("Segoe UI", Font.BOLD, 18));

        campoSenha = new SenhaArredondada("Digite sua senha");
        campoSenha.setBounds(75, 220, 340, 48);
        campoSenha.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoSenha.setMargin(new Insets(0, 12, 0, 45));

        carregarLoginSalvo();

        JLabel iconSenha = new JLabel(
                carregarIcone("/icons/cadeado.png", 32, 32)
        );
        iconSenha.setBounds(30, 228, 32, 32);

        JLabel iconOlho = new JLabel(
                carregarIcone("/icons/olho-fechado.png", 32, 32)
        );
        iconOlho.setBounds(425, 228, 32, 32);

        iconOlho.setCursor(new Cursor(Cursor.HAND_CURSOR));
        iconOlho.setToolTipText("Mostrar senha");

        checkLembrar = new CheckBoxModerno("Lembrar de mim");
        checkLembrar.setBounds(65, 285, 170, 28);
        checkLembrar.setSelected(
                prefs.getBoolean("lembrarUsuario", false)
        );

        JLabel lblEsqueceuSenha =
                new JLabel("Esqueceu a senha?");

        lblEsqueceuSenha.setBounds(250, 285, 160, 28);
        lblEsqueceuSenha.setHorizontalAlignment(SwingConstants.RIGHT);
        lblEsqueceuSenha.setForeground(new Color(230, 230, 230));
        lblEsqueceuSenha.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEsqueceuSenha.setCursor(new Cursor(Cursor.HAND_CURSOR));

        mensagemErro = new JLabel("", SwingConstants.CENTER);
        mensagemErro.setBounds(50, 320, 390, 25);
        mensagemErro.setForeground(new Color(255, 130, 130));
        mensagemErro.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnEntrar = new BotaoArredondado("Entrar");
        btnEntrar.setBounds(120, 360, 250, 50);
        btnEntrar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        box.add(titulo);
        box.add(labelUser);
        box.add(iconUser);
        box.add(campoUsuario);
        box.add(labelSenha);
        box.add(iconSenha);
        box.add(campoSenha);
        box.add(iconOlho);
        box.add(checkLembrar);
        box.add(lblEsqueceuSenha);
        box.add(mensagemErro);
        box.add(btnEntrar);

        painel.add(box);

        final boolean[] senhaVisivel = {false};

        iconOlho.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {

                senhaVisivel[0] = !senhaVisivel[0];

                if (senhaVisivel[0]) {

                    campoSenha.setEchoChar((char) 0);

                    iconOlho.setIcon(
                            carregarIcone(
                                    "/icons/olho.png",
                                    32,
                                    32
                            )
                    );

                    iconOlho.setToolTipText("Ocultar senha");

                } else {

                    campoSenha.setEchoChar('•');

                    iconOlho.setIcon(
                            carregarIcone(
                                    "/icons/olho-fechado.png",
                                    32,
                                    32
                            )
                    );

                    iconOlho.setToolTipText("Mostrar senha");
                }
            }
        });

        lblEsqueceuSenha.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {

                        lblEsqueceuSenha.setText(
                                "<html><u>Esqueceu a senha?</u></html>"
                        );

                        lblEsqueceuSenha.setForeground(
                                new Color(255, 210, 220)
                        );
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {

                        lblEsqueceuSenha.setText(
                                "Esqueceu a senha?"
                        );

                        lblEsqueceuSenha.setForeground(
                                new Color(230, 230, 230)
                        );
                    }

                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {

                        abrirRecuperacaoSenha();
                    }
                }
        );

        btnEntrar.addActionListener(e -> {

            btnEntrar.setEnabled(false);
            btnEntrar.setText("Entrando...");

            Timer timer = new Timer(600, evento -> {

                boolean loginOk = fazerLogin();

                if (!loginOk) {
                    btnEntrar.setEnabled(true);
                    btnEntrar.setText("Entrar");
                }
            });

            timer.setRepeats(false);
            timer.start();
        });

        campoUsuario.addActionListener(e -> btnEntrar.doClick());
        campoSenha.addActionListener(e -> btnEntrar.doClick());

        setContentPane(painel);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);

        iniciarAnimacao();
    }

    private void aplicarIconeJanela() {

        ImageIcon logo = new ImageIcon(
                getClass().getResource("/icons/logo.png")
        );

        setIconImage(logo.getImage());
    }

    private void abrirRecuperacaoSenha() {

        JDialog dialog = new JDialog(
                this,
                "Recuperação de senha",
                true
        );

        dialog.setIconImage(getIconImage());
        dialog.setSize(760, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        JPanel painel = new JPanel();

        painel.setBackground(
                new Color(24, 24, 24)
        );

        painel.setLayout(
                new BoxLayout(
                        painel,
                        BoxLayout.Y_AXIS
                )
        );

        painel.setBorder(
                BorderFactory.createEmptyBorder(
                        40,
                        70,
                        40,
                        70
                )
        );

        JLabel icone =
                new JLabel(
                        carregarIcone(
                                "/icons/cadeado.png",
                                32,
                                32
                        )
                );

        icone.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        JLabel titulo =
                new JLabel(
                        "Recuperação de acesso"
                );

        titulo.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        titulo.setForeground(
                Color.WHITE
        );

        titulo.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        28
                )
        );

        JLabel subtitulo =
                new JLabel(
                        "Não se preocupe, vamos orientar você."
                );

        subtitulo.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        subtitulo.setForeground(
                new Color(190, 190, 190)
        );

        subtitulo.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        15
                )
        );

        JTextArea texto =
                new JTextArea(
                        "Entre em contato com o administrador do sistema\n" +
                                "para redefinir sua senha com segurança.\n\n" +
                                "Por proteção, os dados de acesso não podem\n" +
                                "ser exibidos automaticamente nesta tela."
                );

        texto.setMaximumSize(
                new Dimension(
                        600,
                        180
                )
        );

        texto.setEditable(false);
        texto.setFocusable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setBorder(null);
        texto.setOpaque(false);

        texto.setForeground(
                Color.WHITE
        );

        texto.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        18
                )
        );

        JPanel aviso =
                new JPanel();

        aviso.setMaximumSize(
                new Dimension(
                        600,
                        80
                )
        );

        aviso.setBackground(
                new Color(55, 40, 15)
        );

        aviso.setBorder(
                BorderFactory.createLineBorder(
                        new Color(120, 90, 20)
                )
        );

        JLabel alerta =
                new JLabel(
                        "Dados protegidos por segurança"
                );

        alerta.setForeground(
                new Color(255, 210, 70)
        );

        alerta.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        14
                )
        );

        aviso.add(alerta);

        JButton btnOk =
                new BotaoArredondado(
                        "Entendi"
                );

        btnOk.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        btnOk.setPreferredSize(
                new Dimension(
                        160,
                        42
                )
        );

        btnOk.setMaximumSize(
                new Dimension(
                        160,
                        42
                )
        );

        btnOk.addActionListener(
                e -> dialog.dispose()
        );

        painel.add(icone);
        painel.add(Box.createVerticalStrut(30));
        painel.add(titulo);
        painel.add(Box.createVerticalStrut(10));
        painel.add(subtitulo);
        painel.add(Box.createVerticalStrut(40));
        painel.add(texto);
        painel.add(Box.createVerticalStrut(25));
        painel.add(aviso);
        painel.add(Box.createVerticalStrut(50));
        painel.add(btnOk);

        dialog.setContentPane(painel);
        dialog.setVisible(true);
    }

    private void carregarLoginSalvo() {

        boolean lembrar = prefs.getBoolean("lembrarUsuario", false);

        if (lembrar) {
            campoUsuario.setText(prefs.get("ultimoUsuario", ""));
            campoSenha.setText(prefs.get("ultimaSenha", ""));
        }
    }

    private void salvarLogin(String usuario, String senha) {

        if (checkLembrar.isSelected()) {
            prefs.put("ultimoUsuario", usuario);
            prefs.put("ultimaSenha", senha);
            prefs.putBoolean("lembrarUsuario", true);
        } else {
            prefs.remove("ultimoUsuario");
            prefs.remove("ultimaSenha");
            prefs.putBoolean("lembrarUsuario", false);
        }
    }

    private void iniciarAnimacao() {

        Timer timer = new Timer(15, null);

        timer.addActionListener(e -> {

            if (opacidade < 1f) {
                opacidade += 0.05f;
            }

            if (box.getY() > yFinal) {
                box.setLocation(
                        box.getX(),
                        box.getY() - 3
                );
            }

            if (opacidade >= 1f && box.getY() <= yFinal) {

                opacidade = 1f;

                box.setLocation(
                        box.getX(),
                        yFinal
                );

                timer.stop();
            }

            box.repaint();
        });

        timer.start();
    }

    private void iniciarFadeSaida() {

        Timer timer = new Timer(15, null);

        timer.addActionListener(e -> {

            opacidade -= 0.05f;

            if (opacidade <= 0f) {

                opacidade = 0f;

                timer.stop();

                dispose();

                new MenuPrincipalFrame();
            }

            box.repaint();
        });

        timer.start();
    }

    private boolean fazerLogin() {

        String usuario = campoUsuario.getText();
        String senha = new String(campoSenha.getPassword());

        mensagemErro.setText("");

        LoginController controller = new LoginController();

        if (!controller.validarCampos(usuario, senha)) {

            mensagemErro.setText("Preencha usuário e senha.");
            return false;
        }

        if (controller.autenticar(usuario, senha)) {

            salvarLogin(usuario, senha);
            iniciarFadeSaida();
            return true;

        } else {

            mensagemErro.setText("Usuário ou senha incorretos.");
            return false;
        }
    }

    private ImageIcon carregarIcone(
            String caminho,
            int largura,
            int altura
    ) {

        java.net.URL url = getClass().getResource(caminho);

        if (url == null) {
            return null;
        }

        Image imagem = new ImageIcon(url).getImage();

        Image imagemRedimensionada =
                imagem.getScaledInstance(
                        largura,
                        altura,
                        Image.SCALE_SMOOTH
                );

        return new ImageIcon(imagemRedimensionada);
    }
}