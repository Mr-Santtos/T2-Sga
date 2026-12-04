package sga.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import sga.model.Matricula;
import sga.util.ConexaoBD;
import sga.util.JdbcUtil;

public class MatriculaDAOImpl implements MatriculaDAO {

    private static final String COLUNAS = "m.id_matricula, m.id_aluno, m.id_turma, m.data_matricula, "
            + "m.n1, m.n2, m.exame, m.faltas, m.media_final, m.situacao";

    /** Matricula chamando sp_matricular_aluno (valida status, vagas e pré-requisitos no banco). */
    @Override
    public void inserir(Matricula m) throws SQLException {
        try (Connection con = ConexaoBD.getConexao()) {
            try (CallableStatement cs = con.prepareCall("{call sp_matricular_aluno(?, ?)}")) {
                cs.setInt(1, m.getIdAluno());
                cs.setInt(2, m.getIdTurma());
                cs.execute();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id_matricula FROM matricula WHERE id_aluno = ? AND id_turma = ?")) {
                ps.setInt(1, m.getIdAluno());
                ps.setInt(2, m.getIdTurma());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        m.setIdMatricula(rs.getInt(1));
                    }
                }
            }
        }
    }

    /** Lança N1, N2 e faltas pela procedure; média e situação o banco recalcula. */
    @Override
    public void atualizar(Matricula m) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             CallableStatement cs = con.prepareCall("{call sp_lancar_notas(?, ?, ?, ?)}")) {
            cs.setInt(1, m.getIdMatricula());
            JdbcUtil.setDoubleOuNull(cs, 2, m.getN1());
            JdbcUtil.setDoubleOuNull(cs, 3, m.getN2());
            cs.setInt(4, m.getFaltas());
            cs.execute();
        }
    }

    @Override
    public void lancarExame(int idMatricula, double exame) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             CallableStatement cs = con.prepareCall("{call sp_lancar_exame(?, ?)}")) {
            cs.setInt(1, idMatricula);
            cs.setDouble(2, exame);
            cs.execute();
        }
    }

    @Override
    public void excluir(int id) {
        throw new UnsupportedOperationException(
                "Matrícula não pode ser excluída: o histórico acadêmico deve ser preservado.");
    }

    @Override
    public Matricula buscarPorId(int id) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT " + COLUNAS + " FROM matricula m WHERE m.id_matricula = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public List<Matricula> listarTodos() throws SQLException {
        List<Matricula> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT " + COLUNAS + " FROM matricula m ORDER BY m.id_matricula");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Histórico completo via sp_historico_aluno (já vem ordenado por semestre). */
    @Override
    public List<Matricula> listarHistorico(int idAluno) throws SQLException {
        List<Matricula> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             CallableStatement cs = con.prepareCall("{call sp_historico_aluno(?)}")) {
            cs.setInt(1, idAluno);
            boolean temResultado = cs.execute();
            if (temResultado) {
                try (ResultSet rs = cs.getResultSet()) {
                    while (rs.next()) {
                        Matricula m = new Matricula(rs.getInt("id_matricula"), idAluno, 0, null,
                                JdbcUtil.getDoubleOuNull(rs, "n1"), JdbcUtil.getDoubleOuNull(rs, "n2"),
                                JdbcUtil.getDoubleOuNull(rs, "exame"), rs.getInt("faltas"),
                                JdbcUtil.getDoubleOuNull(rs, "media_final"), rs.getString("situacao"));
                        m.setDadosDeConsulta(rs.getString("semestre"), rs.getString("disciplina"), null,
                                JdbcUtil.getDoubleOuNull(rs, "frequencia"));
                        lista.add(m);
                    }
                }
            }
        }
        return lista;
    }

    @Override
    public List<Matricula> listarPorTurma(int idTurma) throws SQLException {
        String sql = "SELECT " + COLUNAS + ", a.nome AS nome_aluno FROM matricula m "
                + "JOIN aluno a ON a.id_aluno = m.id_aluno WHERE m.id_turma = ? ORDER BY a.nome";
        List<Matricula> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTurma);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Matricula m = mapear(rs);
                    m.setDadosDeConsulta(null, null, rs.getString("nome_aluno"), null);
                    lista.add(m);
                }
            }
        }
        return lista;
    }

    private Matricula mapear(ResultSet rs) throws SQLException {
        return new Matricula(rs.getInt("id_matricula"), rs.getInt("id_aluno"), rs.getInt("id_turma"),
                rs.getDate("data_matricula").toLocalDate(),
                JdbcUtil.getDoubleOuNull(rs, "n1"), JdbcUtil.getDoubleOuNull(rs, "n2"),
                JdbcUtil.getDoubleOuNull(rs, "exame"), rs.getInt("faltas"),
                JdbcUtil.getDoubleOuNull(rs, "media_final"), rs.getString("situacao"));
    }
}
