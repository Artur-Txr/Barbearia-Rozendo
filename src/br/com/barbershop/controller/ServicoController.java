package br.com.barbershop.controller;

import br.com.barbershop.dao.ServicoDAO;
import br.com.barbershop.model.Servico;

import java.util.List;

public class ServicoController {

    private final ServicoDAO servicoDAO = new ServicoDAO();

    public void salvar(String nome, String precoTexto, String duracaoTexto) {

        validarCampos(nome, precoTexto, duracaoTexto);

        double preco = converterPreco(precoTexto);
        int duracao = converterDuracao(duracaoTexto);

        Servico servico = new Servico(
                nome.trim(),
                preco,
                duracao
        );

        servicoDAO.salvar(servico);
    }

    public List<Servico> listar() {
        return servicoDAO.listar();
    }

    public void atualizar(int id, String nome, String precoTexto, String duracaoTexto) {

        if (id <= 0) {
            throw new RuntimeException("Selecione um serviço válido.");
        }

        validarCampos(nome, precoTexto, duracaoTexto);

        double preco = converterPreco(precoTexto);
        int duracao = converterDuracao(duracaoTexto);

        Servico servico = new Servico(
                id,
                nome.trim(),
                preco,
                duracao
        );

        servicoDAO.atualizar(servico);
    }

    public void excluir(int id) {

        if (id <= 0) {
            throw new RuntimeException("Selecione um serviço válido.");
        }

        servicoDAO.excluir(id);
    }

    private void validarCampos(String nome, String precoTexto, String duracaoTexto) {

        if (nome == null || nome.trim().isEmpty()) {
            throw new RuntimeException("Informe o nome do serviço.");
        }

        if (precoTexto == null || precoTexto.trim().isEmpty()) {
            throw new RuntimeException("Informe o preço do serviço.");
        }

        if (duracaoTexto == null || duracaoTexto.trim().isEmpty()) {
            throw new RuntimeException("Informe a duração do serviço.");
        }

        double preco = converterPreco(precoTexto);
        int duracao = converterDuracao(duracaoTexto);

        if (preco <= 0) {
            throw new RuntimeException("O preço precisa ser maior que zero.");
        }

        if (duracao <= 0) {
            throw new RuntimeException("A duração precisa ser maior que zero.");
        }

        if (duracao % 30 != 0) {
            throw new RuntimeException("A duração precisa ser de 30 em 30 minutos. Exemplo: 30, 60 ou 90.");
        }
    }

    private double converterPreco(String precoTexto) {
        try {
            return Double.parseDouble(precoTexto.trim().replace(",", "."));
        } catch (Exception e) {
            throw new RuntimeException("Preço inválido. Use exemplo: 25.00");
        }
    }

    private int converterDuracao(String duracaoTexto) {
        try {
            return Integer.parseInt(duracaoTexto.trim());
        } catch (Exception e) {
            throw new RuntimeException("Duração inválida. Use apenas números. Exemplo: 30");
        }
    }
}