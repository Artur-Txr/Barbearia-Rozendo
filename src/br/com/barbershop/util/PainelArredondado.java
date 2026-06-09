package br.com.barbershop.util;

import javax.swing.*;
import java.awt.*;

public class PainelArredondado extends JPanel {

    private int raio;

    public PainelArredondado(int raio) {
        this.raio = raio;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        // suaviza as bordas (ANTI-ALIAS)
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // fundo arredondado correto
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), raio, raio);

        g2.dispose();
        super.paintComponent(g);
    }
}