package sga.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import sga.model.DesempenhoTurma;
import sga.model.LotacaoTurma;
import sga.model.Turma;
import sga.util.ConexaoBD;
import sga.util.JdbcUtil;

public class TurmaDAOImpl implements TurmaDAO {

    private static final String COLUNAS = "id_turma, id_disciplina, id_professor, semestre, vagas, total_aulas";

    @Override
    public void inserir(Turma t) throws SQLException {
        String sql = "INSERT INTO turma (id_disciplina, id_professor, semestre, vagas, total_aulas) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getIdDisciplina());
            ps.setInt(2, t.getIdProfessor());
            ps.setString(3, t.getSemestre());
            ps.setInt(4, t.getVagas());
            ps.setInt(5, t.getTotalAulas());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    t.setIdTurma(chaves.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Turma t) throws SQLException {
        String sql = "UPDATE turma SET id_disciplina = ?, id_professor = ?, semestre = ?, vagas = ?, "
                + "total_aulas = ? WHERE id_turma = ?";
        try (Connection con = ConexaoBD.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, t.getIdDisciplina());
            ps.setInt(2, t.getIdProfessor());
            ps.setString(3, t.getSemestre());
            ps.setInt(4, t.getVagas());
            ps.setInt(5, t.getTotalAulas());
            ps.setInt(6, t.getIdTurma());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("DELETE FROM turma WHERE id_turma = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Turma buscarPorId(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM turma WHERE id_turma = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public List<Turma> listarTodos() throws SQLException {
        List<Turma> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM turma ORDER BY semestre, id_turma");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public List<LotacaoTurma> listarLotacao() throws SQLException {
        List<LotacaoTurma> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM vw_turmas_lotacao ORDER BY semestre, id_turma");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new LotacaoTurma(rs.getInt("id_turma"), rs.getString("disciplina"),
                        rs.getString("professor"), rs.getString("semestre"), rs.getInt("vagas"),
                        rs.getInt("matriculados"), rs.getInt("vagas_restantes"), rs.getDouble("pct_ocupacao")));
            }
        }
        return lista;
    }

    @Override
    public List<DesempenhoTurma> listarDesempenho() throws SQLException {
        List<DesempenhoTurma> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM vw_desempenho_turma ORDER BY semestre, id_turma");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new DesempenhoTurma(rs.getInt("id_turma"), rs.getString("disciplina"),
                        rs.getString("semestre"), rs.getInt("total_alunos"),
                        JdbcUtil.getDoubleOuNull(rs, "media_turma"), JdbcUtil.getDoubleOuNull(rs, "maior_nota"),
                        JdbcUtil.getDoubleOuNull(rs, "menor_nota"), JdbcUtil.getDoubleOuNull(rs, "pct_aprovados"),
                        JdbcUtil.getDoubleOuNull(rs, "pct_reprovados")));
            }
        }
        return lista;
    }

    private Turma mapear(ResultSet rs) throws SQLException {
        return new Turma(rs.getInt("id_turma"), rs.getInt("id_disciplina"), rs.getInt("id_professor"),
                rs.getString("semestre"), rs.getInt("vagas"), rs.getInt("total_aulas"));
    }
}
