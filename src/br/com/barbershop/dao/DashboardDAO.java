package br.com.barbershop.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    public int contarClientes() {
        return contar("SELECT COUNT(*) FROM cliente");
    }

    public int contarServicos() {
        return contar("SELECT COUNT(*) FROM servico");
    }

    public int contarAgendamentosHoje() {
        return contar("SELECT COUNT(*) FROM agendamento WHERE data = CURDATE()");
    }

    public int contarConcluidosHoje() {
        return contar("""
                SELECT COUNT(*)
                FROM agendamento
                WHERE data = CURDATE()
                AND status = 'Concluído'
                """);
    }

    public int contarAgendamentosPendentes() {
        return contar("""
                SELECT COUNT(*)
                FROM agendamento
                WHERE status = 'Agendado'
                AND data >= CURDATE()
                """);
    }

    public double calcularReceitaHoje() {
        String sql = """
                SELECT COALESCE(SUM(s.preco), 0)
                FROM agendamento a
                INNER JOIN servico s ON s.id = a.id_servico
                WHERE a.data = CURDATE()
                AND a.status = 'Concluído'
                """;

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao calcular receita de hoje: " + e.getMessage());
        }

        return 0;
    }

    public double calcularTaxaConclusaoHoje() {
        int total = contarAgendamentosHoje();

        if (total == 0) {
            return 0;
        }

        int concluidos = contarConcluidosHoje();

        return (concluidos * 100.0) / total;
    }

    public String buscarProximoCliente() {
        String sql = """
                SELECT 
                    COALESCE(c.nome, a.cliente) AS cliente,
                    COALESCE(s.nome, a.servico) AS servico,
                    TIME_FORMAT(a.hora, '%H:%i') AS hora
                FROM agendamento a
                LEFT JOIN cliente c ON c.id = a.id_cliente
                LEFT JOIN servico s ON s.id = a.id_servico
                WHERE a.data = CURDATE()
                AND a.hora >= CURTIME()
                AND a.status = 'Agendado'
                ORDER BY a.hora
                LIMIT 1
                """;

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            if (rs.next()) {
                return rs.getString("cliente")
                        + " - "
                        + rs.getString("servico")
                        + " - "
                        + rs.getString("hora");
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar próximo cliente: " + e.getMessage());
        }

        return "Nenhum";
    }

    public String buscarServicoMaisVendido() {
        String sql = """
                SELECT 
                    COALESCE(s.nome, a.servico) AS servico,
                    COUNT(*) AS total
                FROM agendamento a
                LEFT JOIN servico s ON s.id = a.id_servico
                WHERE a.status = 'Concluído'
                GROUP BY COALESCE(s.nome, a.servico)
                ORDER BY total DESC
                LIMIT 1
                """;

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            if (rs.next()) {
                return rs.getString("servico") + " (" + rs.getInt("total") + ")";
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar serviço mais vendido: " + e.getMessage());
        }

        return "Nenhum";
    }

    public List<String> listarAtividadesRecentes() {
        List<String> atividades = new ArrayList<>();

        String sql = """
                SELECT 
                    COALESCE(c.nome, a.cliente) AS cliente,
                    COALESCE(s.nome, a.servico) AS servico,
                    DATE_FORMAT(a.data, '%d/%m/%Y') AS data,
                    TIME_FORMAT(a.hora, '%H:%i') AS hora,
                    a.status
                FROM agendamento a
                LEFT JOIN cliente c ON c.id = a.id_cliente
                LEFT JOIN servico s ON s.id = a.id_servico
                ORDER BY a.data DESC, a.hora DESC
                LIMIT 5
                """;

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                atividades.add(
                        rs.getString("data")
                                + " • "
                                + rs.getString("hora")
                                + " • "
                                + rs.getString("cliente")
                                + " • "
                                + rs.getString("servico")
                                + " • "
                                + rs.getString("status")
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar atividades recentes: " + e.getMessage());
        }

        return atividades;
    }

    private int contar(String sql) {
        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar dados do dashboard: " + e.getMessage());
        }

        return 0;
    }
}