package br.com.barbershop.controller;

import br.com.barbershop.dao.ClienteDAO;
import br.com.barbershop.model.Cliente;

import java.util.List;

public class ClienteController {

    private ClienteDAO clienteDAO = new ClienteDAO();

    public void salvar(String nome, String telefone, String cpf) {

        if (clienteDAO.nomeExiste(nome)) {
            throw new RuntimeException("Já existe um cliente com esse nome.");
        }

        if (clienteDAO.telefoneExiste(telefone)) {
            throw new RuntimeException("Já existe um cliente com esse telefone.");
        }

        if (clienteDAO.cpfExiste(cpf)) {
            throw new RuntimeException("Já existe um cliente com esse CPF.");
        }

        Cliente cliente = new Cliente(nome, telefone, cpf);
        clienteDAO.salvar(cliente);
    }

    public boolean nomeExiste(String nome) {
        return clienteDAO.nomeExiste(nome);
    }

    public boolean telefoneExiste(String telefone) {
        return clienteDAO.telefoneExiste(telefone);
    }

    public boolean cpfExiste(String cpf) {
        return clienteDAO.cpfExiste(cpf);
    }

    public List<Cliente> listar() {
        return clienteDAO.listar();
    }

    public void atualizar(int id, String nome, String telefone, String cpf) {
        Cliente cliente = new Cliente();
        cliente.setId(id);
        cliente.setNome(nome);
        cliente.setTelefone(telefone);
        cliente.setCpf(cpf);

        clienteDAO.atualizar(cliente);
    }

    public void excluir(int id) {
        clienteDAO.excluir(id);
    }
}