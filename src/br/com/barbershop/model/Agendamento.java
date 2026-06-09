package br.com.barbershop.model;

public class Agendamento {

    private int id;
    private int idCliente;
    private int idServico;
    private String cliente;
    private String servico;
    private String data;
    private String hora;
    private String status;

    public Agendamento() {
    }

    public Agendamento(String cliente, String servico, String data, String hora, String status) {
        this.cliente = cliente;
        this.servico = servico;
        this.data = data;
        this.hora = hora;
        this.status = status;
    }

    public Agendamento(int idCliente, int idServico, String cliente, String servico, String data, String hora, String status) {
        this.idCliente = idCliente;
        this.idServico = idServico;
        this.cliente = cliente;
        this.servico = servico;
        this.data = data;
        this.hora = hora;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdServico() {
        return idServico;
    }

    public void setIdServico(int idServico) {
        this.idServico = idServico;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getServico() {
        return servico;
    }

    public void setServico(String servico) {
        this.servico = servico;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}