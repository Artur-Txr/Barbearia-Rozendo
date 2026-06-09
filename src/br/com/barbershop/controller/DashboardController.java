package br.com.barbershop.controller;

import br.com.barbershop.dao.DashboardDAO;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class DashboardController {

    private final DashboardDAO dashboardDAO =
            new DashboardDAO();

    public int contarClientes() {
        return dashboardDAO.contarClientes();
    }

    public int contarServicos() {
        return dashboardDAO.contarServicos();
    }

    public int contarAgendamentosHoje() {
        return dashboardDAO.contarAgendamentosHoje();
    }

    public int contarConcluidosHoje() {
        return dashboardDAO.contarConcluidosHoje();
    }

    public int contarAgendamentosPendentes() {
        return dashboardDAO.contarAgendamentosPendentes();
    }

    public String calcularReceitaHoje() {
        NumberFormat formato =
                NumberFormat.getCurrencyInstance(
                        new Locale("pt","BR")
                );

        return formato.format(
                dashboardDAO.calcularReceitaHoje()
        );
    }

    public String calcularTaxaConclusaoHoje() {
        return String.format(
                "%.0f%%",
                dashboardDAO.calcularTaxaConclusaoHoje()
        );
    }

    public String buscarProximoCliente() {
        return dashboardDAO.buscarProximoCliente();
    }

    public String buscarServicoMaisVendido() {
        return dashboardDAO.buscarServicoMaisVendido();
    }

    public List<String> listarAtividadesRecentes() {
        return dashboardDAO.listarAtividadesRecentes();
    }
}