package br.com.barbershop.util;

import javax.swing.*;
import java.awt.*;

public class SenhaArredondada extends JPasswordField {

    private String placeholder;

    public SenhaArredondada(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    public SenhaArredondada() {
        this("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(235, 235, 235));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

        super.paintComponent(g);

        if (getPassword().length == 0 && !placeholder.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));

            Insets in = getInsets();
            g2.drawString(placeholder, in.left, getHeight() / 2 + 5);
        }

        g2.dispose();
    }
}