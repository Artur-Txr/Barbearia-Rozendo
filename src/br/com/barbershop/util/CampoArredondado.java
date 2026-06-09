package br.com.barbershop.util;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.text.MaskFormatter;
import java.awt.*;

public class CampoArredondado extends JTextField {

    private String placeholder;

    public CampoArredondado(String placeholder) {
        this.placeholder = placeholder;
        configurarCampo(this);
    }

    public CampoArredondado() {
        this("");
    }

    public static JFormattedTextField criarComMascara(String mascara) {
        try {
            MaskFormatter formatter = new MaskFormatter(mascara);
            formatter.setPlaceholderCharacter('_');

            JFormattedTextField campo = new JFormattedTextField(formatter) {
                @Override
                protected void paintComponent(Graphics g) {
                    pintarFundo(g, this);
                    super.paintComponent(g);
                }
            };

            configurarCampo(campo);
            return campo;

        } catch (Exception e) {
            return new JFormattedTextField();
        }
    }

    public static <T> JComboBox<T> criarCombo() {
        JComboBox<T> combo = new JComboBox<T>() {
            @Override
            protected void paintComponent(Graphics g) {
                pintarFundo(g, this);
                super.paintComponent(g);
            }
        };

        combo.setOpaque(false);
        combo.setFocusable(false);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setForeground(Color.BLACK);
        combo.setBackground(new Color(235, 235, 235));

        combo.setPreferredSize(new Dimension(430, 45));
        combo.setMinimumSize(new Dimension(430, 45));

        combo.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list,
                        value,
                        index,
                        isSelected,
                        cellHasFocus
                );

                label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

                return label;
            }
        });

        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton seta = new JButton("▼");
                seta.setBorder(null);
                seta.setContentAreaFilled(false);
                seta.setFocusable(false);
                seta.setForeground(new Color(60, 60, 60));
                seta.setFont(new Font("Segoe UI", Font.BOLD, 10));
                return seta;
            }
        });

        return combo;
    }

    private static void configurarCampo(JTextField campo) {
        campo.setOpaque(false);
        campo.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        campo.setPreferredSize(new Dimension(430, 45));
        campo.setMinimumSize(new Dimension(430, 45));
    }

    private static void pintarFundo(Graphics g, JComponent componente) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(new Color(235, 235, 235));

        g2.fillRoundRect(
                0,
                0,
                componente.getWidth(),
                componente.getHeight(),
                25,
                25
        );

        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        pintarFundo(g, this);
        super.paintComponent(g);

        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(Color.GRAY);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));

            Insets in = getInsets();

            g2.drawString(
                    placeholder,
                    in.left,
                    getHeight() / 2 + 5
            );

            g2.dispose();
        }
    }
}