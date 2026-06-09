package br.com.barbershop.util;

import javax.swing.*;
import java.awt.*;

public class BotaoArredondado extends JButton {

    private Color corNormal = new Color(166,43,63);
    private Color corHover = new Color(190,55,78);

    private Color corAtual = corNormal;

    private Timer animacao;

    public BotaoArredondado(String texto) {

        super(texto);

        setFont(new Font("Segoe UI", Font.BOLD,14));
        setForeground(Color.WHITE);

        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setBorder(null);

        setCursor(new Cursor(Cursor.HAND_CURSOR));

        setPreferredSize(new Dimension(120,42));

        addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {

                animarCor(corHover);

                setLocation(
                        getX(),
                        getY()-1
                );
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {

                animarCor(corNormal);

                setLocation(
                        getX(),
                        getY()+1
                );
            }
        });
    }

    private void animarCor(Color destino){

        if(animacao!=null && animacao.isRunning()){
            animacao.stop();
        }

        animacao = new Timer(15,null);

        animacao.addActionListener(e->{

            int r = aproximar(
                    corAtual.getRed(),
                    destino.getRed()
            );

            int g = aproximar(
                    corAtual.getGreen(),
                    destino.getGreen()
            );

            int b = aproximar(
                    corAtual.getBlue(),
                    destino.getBlue()
            );

            corAtual = new Color(r,g,b);

            repaint();

            if(corAtual.equals(destino)){
                animacao.stop();
            }

        });

        animacao.start();
    }

    private int aproximar(int atual,int destino){

        if(atual<destino){
            return Math.min(atual+8,destino);
        }

        if(atual>destino){
            return Math.max(atual-8,destino);
        }

        return atual;
    }

    @Override
    protected void paintComponent(Graphics g){

        Graphics2D g2=(Graphics2D)g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(
                new Color(0,0,0,45)
        );

        g2.fillRoundRect(
                3,
                4,
                getWidth()-6,
                getHeight()-2,
                22,
                22
        );

        g2.setColor(corAtual);

        g2.fillRoundRect(
                0,
                0,
                getWidth(),
                getHeight()-4,
                22,
                22
        );

        g2.dispose();

        super.paintComponent(g);
    }
}