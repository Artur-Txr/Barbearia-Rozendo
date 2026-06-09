package br.com.barbershop.util;

import javax.swing.*;
import java.awt.*;

public class CheckBoxModerno extends JCheckBox {

    public CheckBoxModerno(String texto) {
        super(texto);

        setOpaque(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 12));
        setIcon(new IconeCheck(false));
        setSelectedIcon(new IconeCheck(true));
    }

    private static class IconeCheck implements Icon {

        private final boolean selecionado;

        public IconeCheck(boolean selecionado) {
            this.selecionado = selecionado;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(new Color(255, 255, 255, 70));
            g2.fillRoundRect(x, y + 2, 18, 18, 8, 8);

            g2.setColor(new Color(255, 255, 255, 110));
            g2.drawRoundRect(x, y + 2, 18, 18, 8, 8);

            if (selecionado) {
                g2.setColor(new Color(166, 43, 63));
                g2.fillRoundRect(x + 4, y + 6, 10, 10, 5, 5);
            }

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 24;
        }

        @Override
        public int getIconHeight() {
            return 24;
        }
    }
}