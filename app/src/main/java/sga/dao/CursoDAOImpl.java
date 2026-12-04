package sga.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import sga.model.Curso;
import sga.util.ConexaoBD;

public class CursoDAOImpl implements CursoDAO {

    private static final String COLUNAS = "id_curso, nome, carga_horaria_total, turno";

    @Override
    public void inserir(Curso c) throws SQLException {
        String sql = "INSERT INTO curso (nome, carga_horaria_total, turno) VALUES (?, ?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNome());
            ps.setInt(2, c.getCargaHorariaTotal());
            ps.setString(3, c.getTurno());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    c.setIdCurso(chaves.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Curso c) throws SQLException {
        String sql = "UPDATE curso SET nome = ?, carga_horaria_total = ?, turno = ? WHERE id_curso = ?";
        try (Connection con = ConexaoBD.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setInt(2, c.getCargaHorariaTotal());
            ps.setString(3, c.getTurno());
            ps.setInt(4, c.getIdCurso());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM curso WHERE id_curso = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Curso buscarPorId(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM curso WHERE id_curso = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public List<Curso> listarTodos() throws SQLException {
        List<Curso> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM curso ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Curso mapear(ResultSet rs) throws SQLException {
        return new Curso(rs.getInt("id_curso"), rs.getString("nome"),
                rs.getInt("carga_horaria_total"), rs.getString("turno"));
    }
}
