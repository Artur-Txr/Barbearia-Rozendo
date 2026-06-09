package br.com.barbershop.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class GraficoDAO {

    public Map<String, Double> receitaSemanal() {
        Map<String, Double> dados = new LinkedHashMap<>();

        dados.put("Seg", 0.0);
        dados.put("Ter", 0.0);
        dados.put("Qua", 0.0);
        dados.put("Qui", 0.0);
        dados.put("Sex", 0.0);
        dados.put("Sáb", 0.0);
        dados.put("Dom", 0.0);

        String sql = """
                SELECT
                    CASE DAYOFWEEK(a.data)
                        WHEN 2 THEN 'Seg'
                        WHEN 3 THEN 'Ter'
                        WHEN 4 THEN 'Qua'
                        WHEN 5 THEN 'Qui'
                        WHEN 6 THEN 'Sex'
                        WHEN 7 THEN 'Sáb'
                        WHEN 1 THEN 'Dom'
                    END AS periodo,
                    COALESCE(SUM(s.preco), 0) AS total
                FROM agendamento a
                INNER JOIN servico s ON a.id_servico = s.id
                WHERE YEARWEEK(a.data, 1) = YEARWEEK(CURDATE(), 1)
                AND a.status = 'Concluído'
                GROUP BY DAYOFWEEK(a.data), periodo
                ORDER BY DAYOFWEEK(a.data)
                """;

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                dados.put(
                        rs.getString("periodo"),
                        rs.getDouble("total")
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erro ao gerar gráfico semanal: " + e.getMessage()
            );
        }

        return dados;
    }

    public Map<String, Double> receitaMensal() {
        Map<String, Double> dados = new LinkedHashMap<>();

        dados.put("Semana 1", 0.0);
        dados.put("Semana 2", 0.0);
        dados.put("Semana 3", 0.0);
        dados.put("Semana 4", 0.0);
        dados.put("Semana 5", 0.0);

        String sql = """
                SELECT
                    CEIL(DAY(a.data) / 7) AS semana,
                    COALESCE(SUM(s.preco), 0) AS total
                FROM agendamento a
                INNER JOIN servico s ON a.id_servico = s.id
                WHERE MONTH(a.data) = MONTH(CURDATE())
                AND YEAR(a.data) = YEAR(CURDATE())
                AND a.status = 'Concluído'
                GROUP BY semana
                ORDER BY semana
                """;

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                String periodo = "Semana " + rs.getInt("semana");

                dados.put(
                        periodo,
                        rs.getDouble("total")
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erro ao gerar gráfico mensal: " + e.getMessage()
            );
        }

        return dados;
    }
}