package br.com.barbershop.dao;

import br.com.barbershop.model.Servico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ServicoDAO {

    public void salvar(Servico servico) {
        String sql = "INSERT INTO servico (nome, preco, duracao) VALUES (?, ?, ?)";

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setString(1, servico.getNome());
            stmt.setDouble(2, servico.getPreco());
            stmt.setInt(3, servico.getDuracao());

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar serviço: " + e.getMessage());
        }
    }

    public List<Servico> listar() {
        List<Servico> lista = new ArrayList<>();

        String sql = "SELECT id, nome, preco, duracao FROM servico ORDER BY nome ASC";

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {

            while (rs.next()) {
                Servico servico = new Servico();

                servico.setId(rs.getInt("id"));
                servico.setNome(rs.getString("nome"));
                servico.setPreco(rs.getDouble("preco"));
                servico.setDuracao(rs.getInt("duracao"));

                lista.add(servico);
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar serviços: " + e.getMessage());
        }

        return lista;
    }

    public void atualizar(Servico servico) {
        String sql = "UPDATE servico SET nome = ?, preco = ?, duracao = ? WHERE id = ?";

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setString(1, servico.getNome());
            stmt.setDouble(2, servico.getPreco());
            stmt.setInt(3, servico.getDuracao());
            stmt.setInt(4, servico.getId());

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar serviço: " + e.getMessage());
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM servico WHERE id = ?";

        try (
                Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Não foi possível excluir o serviço. Verifique se ele possui agendamentos vinculados."
            );
        }
    }
}