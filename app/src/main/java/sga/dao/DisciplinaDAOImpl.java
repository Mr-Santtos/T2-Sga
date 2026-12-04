package sga.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import sga.model.Disciplina;
import sga.util.ConexaoBD;

public class DisciplinaDAOImpl implements DisciplinaDAO {

    private static final String COLUNAS = "id_disciplina, id_curso, nome, carga_horaria, periodo";

    @Override
    public void inserir(Disciplina d) throws SQLException {
        String sql = "INSERT INTO disciplina (id_curso, nome, carga_horaria, periodo) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getIdCurso());
            ps.setString(2, d.getNome());
            ps.setInt(3, d.getCargaHoraria());
            ps.setInt(4, d.getPeriodo());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    d.setIdDisciplina(chaves.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Disciplina d) throws SQLException {
        String sql = "UPDATE disciplina SET id_curso = ?, nome = ?, carga_horaria = ?, periodo = ? "
                + "WHERE id_disciplina = ?";
        try (Connection con = ConexaoBD.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, d.getIdCurso());
            ps.setString(2, d.getNome());
            ps.setInt(3, d.getCargaHoraria());
            ps.setInt(4, d.getPeriodo());
            ps.setInt(5, d.getIdDisciplina());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM disciplina WHERE id_disciplina = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Disciplina buscarPorId(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT " + COLUNAS + " FROM disciplina WHERE id_disciplina = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public List<Disciplina> listarTodos() throws SQLException {
        List<Disciplina> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT " + COLUNAS + " FROM disciplina ORDER BY id_curso, periodo, nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public void adicionarPreRequisito(int idDisciplina, int idDisciplinaRequisito) throws SQLException {
        String sql = "INSERT INTO pre_requisito (id_disciplina, id_disciplina_requisito) VALUES (?, ?)";
        try (Connection con = ConexaoBD.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDisciplina);
            ps.setInt(2, idDisciplinaRequisito);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Disciplina> listarPreRequisitos(int idDisciplina) throws SQLException {
        String sql = "SELECT d.id_disciplina, d.id_curso, d.nome, d.carga_horaria, d.periodo "
                + "FROM pre_requisito pr JOIN disciplina d ON d.id_disciplina = pr.id_disciplina_requisito "
                + "WHERE pr.id_disciplina = ? ORDER BY d.nome";
        List<Disciplina> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDisciplina);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Disciplina mapear(ResultSet rs) throws SQLException {
        return new Disciplina(rs.getInt("id_disciplina"), rs.getInt("id_curso"), rs.getString("nome"),
                rs.getInt("carga_horaria"), rs.getInt("periodo"));
    }
}
