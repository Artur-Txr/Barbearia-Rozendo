package br.com.barbershop.controller;

import br.com.barbershop.dao.GraficoDAO;

import java.util.Map;

public class GraficoController {

    private final GraficoDAO graficoDAO = new GraficoDAO();

    public Map<String, Double> receitaSemanal() {
        return graficoDAO.receitaSemanal();
    }

    public Map<String, Double> receitaMensal() {
        return graficoDAO.receitaMensal();
    }
}