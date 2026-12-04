package sga.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import sga.model.Aluno;
import sga.util.ConexaoBD;
import sga.util.JdbcUtil;

public class AlunoDAOImpl implements AlunoDAO {

    private static final String COLUNAS =
            "id_aluno, ra, nome, cpf, email, data_nascimento, id_curso, status";

    @Override
    public void inserir(Aluno a) throws SQLException {
        String sql = "INSERT INTO aluno (ra, nome, cpf, email, data_nascimento, id_curso, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getRa());
            ps.setString(2, a.getNome());
            ps.setString(3, a.getCpf());
            ps.setString(4, a.getEmail());
            ps.setDate(5, Date.valueOf(a.getDataNascimento()));
            ps.setInt(6, a.getIdCurso());
            ps.setString(7, a.getStatus());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    a.setIdAluno(chaves.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Aluno a) throws SQLException {
        String sql = "UPDATE aluno SET ra = ?, nome = ?, cpf = ?, email = ?, data_nascimento = ?, "
                + "id_curso = ?, status = ? WHERE id_aluno = ?";
        try (Connection con = ConexaoBD.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getRa());
            ps.setString(2, a.getNome());
            ps.setString(3, a.getCpf());
            ps.setString(4, a.getEmail());
            ps.setDate(5, Date.valueOf(a.getDataNascimento()));
            ps.setInt(6, a.getIdCurso());
            ps.setString(7, a.getStatus());
            ps.setInt(8, a.getIdAluno());
            ps.executeUpdate();
        }
    }

    /** O trigger trg_bloqueia_exclusao_aluno impede excluir quem tem histórico. */
    @Override
    public void excluir(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM aluno WHERE id_aluno = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Aluno buscarPorId(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM aluno WHERE id_aluno = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public List<Aluno> listarTodos() throws SQLException {
        List<Aluno> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM aluno ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public Double coeficienteRendimento(int idAluno) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT fn_cr_aluno(?) AS cr")) {
            ps.setInt(1, idAluno);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? JdbcUtil.getDoubleOuNull(rs, "cr") : null;
            }
        }
    }

    private Aluno mapear(ResultSet rs) throws SQLException {
        return new Aluno(rs.getInt("id_aluno"), rs.getString("ra"), rs.getString("nome"), rs.getString("cpf"),
                rs.getString("email"), rs.getDate("data_nascimento").toLocalDate(),
                rs.getInt("id_curso"), rs.getString("status"));
    }
}
