package br.com.barbershop.controller;

import br.com.barbershop.dao.AgendamentoDAO;
import br.com.barbershop.model.Agendamento;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;

public class AgendamentoController {

    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    public void salvar(int idCliente, int idServico, String cliente, String servico,
                       String data, String hora, String status, int duracaoMinutos) {

        validarCampos(idCliente, idServico, cliente, servico, data, hora, status, duracaoMinutos);

        if (!agendamentoDAO.horarioDisponivel(data, hora, duracaoMinutos)) {
            throw new RuntimeException("Este horário entra em conflito com outro agendamento.");
        }

        Agendamento agendamento = new Agendamento(
                idCliente,
                idServico,
                cliente.trim(),
                servico.trim(),
                data.trim(),
                hora.trim(),
                status.trim()
        );

        agendamentoDAO.salvar(agendamento);
    }

    public List<Agendamento> listar() {
        return agendamentoDAO.listar();
    }

    public List<Agendamento> listarPorData(String data) {
        validarData(data);
        return agendamentoDAO.listarPorData(data);
    }

    public void excluir(int id) {
        if (id <= 0) {
            throw new RuntimeException("Selecione um agendamento válido.");
        }

        agendamentoDAO.excluir(id);
    }

    public void concluir(int id) {
        atualizarStatus(id, "Concluído");
    }

    public void cancelar(int id) {
        atualizarStatus(id, "Cancelado");
    }

    public void reagendar(int id, String novaData, String novaHora) {
        remarcar(id, novaData, novaHora);
    }

    public void remarcar(int id, String novaData, String novaHora) {
        if (id <= 0) {
            throw new RuntimeException("Selecione um agendamento válido.");
        }

        validarData(novaData);
        validarHora(novaHora);

        int duracao = agendamentoDAO.buscarDuracaoDoAgendamento(id);

        if (!agendamentoDAO.horarioDisponivel(novaData, novaHora, duracao, id)) {
            throw new RuntimeException("Este horário entra em conflito com outro agendamento.");
        }

        agendamentoDAO.remarcar(id, novaData.trim(), novaHora.trim());
    }

    public String proximoHorarioDisponivel(String data) {
        validarData(data);
        return agendamentoDAO.proximoHorarioDisponivel(data);
    }

    public String proximoHorarioDisponivel(String data, int duracao) {
        validarData(data);

        if (duracao <= 0) {
            duracao = 30;
        }

        return agendamentoDAO.proximoHorarioDisponivel(data, duracao);
    }

    public List<String> listarHorariosOcupados(String data) {
        validarData(data);
        return agendamentoDAO.listarHorariosOcupados(data);
    }

    public int contarPorData(String data) {
        validarData(data);
        return agendamentoDAO.contarPorData(data);
    }

    public int contarPorDataEStatus(String data, String status) {
        validarData(data);

        if (status == null || status.trim().isEmpty()) {
            throw new RuntimeException("Status inválido.");
        }

        return agendamentoDAO.contarPorDataEStatus(data, status.trim());
    }

    public int contarAgendamentosHoje() {
        String hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        return contarPorData(hoje);
    }

    public int contarConcluidosHoje() {
        String hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        return contarPorDataEStatus(hoje, "Concluído");
    }

    public int contarCanceladosHoje() {
        String hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        return contarPorDataEStatus(hoje, "Cancelado");
    }

    public Agendamento buscarProximoAgendamentoHoje() {
        String dataHoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String horaAtual = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));

        return agendamentoDAO.buscarProximoAgendamento(dataHoje, horaAtual);
    }

    public Agendamento buscarProximoAgendamento(String data, String horaAtual) {
        validarData(data);
        validarHora(horaAtual);

        return agendamentoDAO.buscarProximoAgendamento(data, horaAtual);
    }

    private void atualizarStatus(int id, String status) {
        if (id <= 0) {
            throw new RuntimeException("Selecione um agendamento válido.");
        }

        agendamentoDAO.atualizarStatus(id, status);
    }

    private void validarCampos(int idCliente, int idServico, String cliente, String servico,
                               String data, String hora, String status, int duracao) {

        if (idCliente <= 0) {
            throw new RuntimeException("Cliente inválido.");
        }

        if (idServico <= 0) {
            throw new RuntimeException("Serviço inválido.");
        }

        if (cliente == null || cliente.trim().isEmpty()) {
            throw new RuntimeException("Cliente obrigatório.");
        }

        if (servico == null || servico.trim().isEmpty()) {
            throw new RuntimeException("Serviço obrigatório.");
        }

        validarData(data);
        validarHora(hora);

        if (status == null || status.trim().isEmpty()) {
            throw new RuntimeException("Status obrigatório.");
        }

        if (duracao <= 0) {
            throw new RuntimeException("Duração inválida.");
        }
    }

    private void validarData(String data) {
        if (data == null || data.trim().isEmpty()) {
            throw new RuntimeException("Informe a data.");
        }

        try {
            LocalDate.parse(data.trim(), FORMATO_DATA);
        } catch (Exception e) {
            throw new RuntimeException("Data inválida. Use dd/MM/aaaa.");
        }
    }

    private void validarHora(String hora) {
        if (hora == null || hora.trim().isEmpty()) {
            throw new RuntimeException("Informe a hora.");
        }

        try {
            LocalTime.parse(hora.trim(), FORMATO_HORA);
        } catch (Exception e) {
            throw new RuntimeException("Hora inválida. Use HH:mm.");
        }
    }
}