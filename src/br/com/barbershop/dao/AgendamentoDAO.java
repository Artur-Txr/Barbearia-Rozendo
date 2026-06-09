package br.com.barbershop.dao;

import br.com.barbershop.model.Agendamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoDAO {

    private static final DateTimeFormatter FORMATO_TELA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter FORMATO_BANCO =
            DateTimeFormatter.ofPattern("uuuu-MM-dd");

    public void salvar(Agendamento agendamento) {
        String sql = """
                INSERT INTO agendamento
                (id_cliente, id_servico, cliente, servico, data, hora, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, agendamento.getIdCliente());
            stmt.setInt(2, agendamento.getIdServico());
            stmt.setString(3, agendamento.getCliente());
            stmt.setString(4, agendamento.getServico());
            stmt.setString(5, dataParaBanco(agendamento.getData()));
            stmt.setString(6, agendamento.getHora());
            stmt.setString(7, agendamento.getStatus());

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar agendamento: " + e.getMessage());
        }
    }

    public List<Agendamento> listar() {
        List<Agendamento> lista = new ArrayList<>();

        String sql = """
                SELECT a.*,
                       COALESCE(c.nome, a.cliente) AS nome_cliente,
                       COALESCE(s.nome, a.servico) AS nome_servico
                FROM agendamento a
                LEFT JOIN cliente c ON c.id = a.id_cliente
                LEFT JOIN servico s ON s.id = a.id_servico
                ORDER BY a.data, a.hora
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(montar(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar agendamentos: " + e.getMessage());
        }

        return lista;
    }

    public List<Agendamento> listarPorData(String data) {
        List<Agendamento> lista = new ArrayList<>();

        String sql = """
                SELECT a.*,
                       COALESCE(c.nome, a.cliente) AS nome_cliente,
                       COALESCE(s.nome, a.servico) AS nome_servico
                FROM agendamento a
                LEFT JOIN cliente c ON c.id = a.id_cliente
                LEFT JOIN servico s ON s.id = a.id_servico
                WHERE a.data = ?
                ORDER BY a.hora
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dataParaBanco(data));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar agenda: " + e.getMessage());
        }

        return lista;
    }

    public void excluir(int id) {
        String sql = "DELETE FROM agendamento WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao excluir agendamento: " + e.getMessage());
        }
    }

    public void atualizarStatus(int id, String status) {
        String sql = "UPDATE agendamento SET status = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar status: " + e.getMessage());
        }
    }

    public boolean horarioDisponivel(String data, String hora, int duracaoMinutos) {
        return horarioDisponivel(data, hora, duracaoMinutos, -1);
    }

    public boolean horarioDisponivel(String data, String hora, int duracaoMinutos, int ignorarId) {
        String sql = """
                SELECT a.id, a.hora, s.duracao
                FROM agendamento a
                LEFT JOIN servico s ON s.id = a.id_servico
                WHERE a.data = ?
                AND a.status <> 'Cancelado'
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dataParaBanco(data));

            try (ResultSet rs = stmt.executeQuery()) {
                LocalTime novoInicio = LocalTime.parse(hora);
                LocalTime novoFim = novoInicio.plusMinutes(duracaoMinutos);

                while (rs.next()) {
                    int id = rs.getInt("id");

                    if (id == ignorarId) {
                        continue;
                    }

                    int duracaoExistente = rs.getInt("duracao");

                    if (duracaoExistente <= 0) {
                        duracaoExistente = 30;
                    }

                    LocalTime inicioExistente = LocalTime.parse(rs.getString("hora"));
                    LocalTime fimExistente = inicioExistente.plusMinutes(duracaoExistente);

                    boolean conflito = novoInicio.isBefore(fimExistente)
                            && novoFim.isAfter(inicioExistente);

                    if (conflito) {
                        return false;
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao verificar horário: " + e.getMessage());
        }

        return true;
    }

    public String proximoHorarioDisponivel(String data) {
        return proximoHorarioDisponivel(data, 30);
    }

    public String proximoHorarioDisponivel(String data, int duracaoMinutos) {
        String[] horarios = {
                "08:00", "08:30", "09:00", "09:30", "10:00", "10:30",
                "11:00", "11:30", "13:00", "13:30", "14:00", "14:30",
                "15:00", "15:30", "16:00", "16:30", "17:00", "17:30"
        };

        for (String horario : horarios) {
            if (horarioDisponivel(data, horario, duracaoMinutos)) {
                return horario;
            }
        }

        return "Sem horários livres";
    }

    public List<String> listarHorariosOcupados(String data) {
        List<String> horarios = new ArrayList<>();

        String sql = """
                SELECT hora
                FROM agendamento
                WHERE data = ?
                AND status <> 'Cancelado'
                ORDER BY hora
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dataParaBanco(data));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    horarios.add(rs.getString("hora"));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar horários ocupados: " + e.getMessage());
        }

        return horarios;
    }

    public int buscarDuracaoDoAgendamento(int id) {
        String sql = """
                SELECT s.duracao
                FROM agendamento a
                LEFT JOIN servico s ON s.id = a.id_servico
                WHERE a.id = ?
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int duracao = rs.getInt("duracao");

                    if (duracao > 0) {
                        return duracao;
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar duração do agendamento: " + e.getMessage());
        }

        return 30;
    }

    public void remarcar(int id, String data, String hora) {
        String sql = """
                UPDATE agendamento
                SET data = ?, hora = ?, status = 'Agendado'
                WHERE id = ?
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dataParaBanco(data));
            stmt.setString(2, hora);
            stmt.setInt(3, id);

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao remarcar agendamento: " + e.getMessage());
        }
    }

    public int contarPorData(String data) {
        String sql = "SELECT COUNT(*) FROM agendamento WHERE data = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dataParaBanco(data));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao contar agendamentos: " + e.getMessage());
        }

        return 0;
    }

    public int contarPorDataEStatus(String data, String status) {
        String sql = """
                SELECT COUNT(*)
                FROM agendamento
                WHERE data = ?
                AND status = ?
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dataParaBanco(data));
            stmt.setString(2, status);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao contar por status: " + e.getMessage());
        }

        return 0;
    }

    public Agendamento buscarProximoAgendamento(String data, String horaAtual) {
        String sql = """
                SELECT a.*,
                       COALESCE(c.nome, a.cliente) AS nome_cliente,
                       COALESCE(s.nome, a.servico) AS nome_servico
                FROM agendamento a
                LEFT JOIN cliente c ON c.id = a.id_cliente
                LEFT JOIN servico s ON s.id = a.id_servico
                WHERE a.data = ?
                AND a.hora >= ?
                AND a.status = 'Agendado'
                ORDER BY a.hora
                LIMIT 1
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, dataParaBanco(data));
            stmt.setString(2, horaAtual);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montar(rs);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar próximo agendamento: " + e.getMessage());
        }

        return null;
    }

    private Agendamento montar(ResultSet rs) throws Exception {
        Agendamento a = new Agendamento();

        a.setId(rs.getInt("id"));
        a.setIdCliente(rs.getInt("id_cliente"));
        a.setIdServico(rs.getInt("id_servico"));

        try {
            a.setCliente(rs.getString("nome_cliente"));
        } catch (Exception e) {
            a.setCliente(rs.getString("cliente"));
        }

        try {
            a.setServico(rs.getString("nome_servico"));
        } catch (Exception e) {
            a.setServico(rs.getString("servico"));
        }

        a.setData(dataParaTela(rs.getString("data")));
        a.setHora(rs.getString("hora"));
        a.setStatus(rs.getString("status"));

        return a;
    }

    private String dataParaBanco(String data) {
        if (data == null || data.trim().isEmpty()) {
            return data;
        }

        String valor = data.trim();

        if (valor.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return valor;
        }

        LocalDate localDate = LocalDate.parse(valor, FORMATO_TELA);
        return localDate.format(FORMATO_BANCO);
    }

    private String dataParaTela(String data) {
        if (data == null || data.trim().isEmpty()) {
            return data;
        }

        String valor = data.trim();

        if (valor.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return valor;
        }

        LocalDate localDate = LocalDate.parse(valor, FORMATO_BANCO);
        return localDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}