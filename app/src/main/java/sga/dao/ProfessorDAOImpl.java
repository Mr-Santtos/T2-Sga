package sga.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import sga.model.Professor;
import sga.util.ConexaoBD;

public class ProfessorDAOImpl implements ProfessorDAO {

    private static final String COLUNAS = "id_professor, nome, cpf, email, titulacao, data_admissao";

    @Override
    public void inserir(Professor p) throws SQLException {
        String sql = "INSERT INTO professor (nome, cpf, email, titulacao, data_admissao) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getCpf());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getTitulacao());
            ps.setDate(5, Date.valueOf(p.getDataAdmissao()));
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    p.setIdProfessor(chaves.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Professor p) throws SQLException {
        String sql = "UPDATE professor SET nome = ?, cpf = ?, email = ?, titulacao = ?, data_admissao = ? "
                + "WHERE id_professor = ?";
        try (Connection con = ConexaoBD.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getCpf());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getTitulacao());
            ps.setDate(5, Date.valueOf(p.getDataAdmissao()));
            ps.setInt(6, p.getIdProfessor());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM professor WHERE id_professor = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Professor buscarPorId(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT " + COLUNAS + " FROM professor WHERE id_professor = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public List<Professor> listarTodos() throws SQLException {
        List<Professor> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM professor ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Professor mapear(ResultSet rs) throws SQLException {
        return new Professor(rs.getInt("id_professor"), rs.getString("nome"), rs.getString("cpf"),
                rs.getString("email"), rs.getString("titulacao"), rs.getDate("data_admissao").toLocalDate());
    }
}
