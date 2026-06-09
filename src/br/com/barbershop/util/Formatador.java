package br.com.barbershop.util;

import java.text.NumberFormat;
import java.util.Locale;

public class Formatador {

    public static String moeda(double valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return formato.format(valor);
    }

    public static String duracao(int minutos) {
        return minutos + " min";
    }
}