package sga.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import sga.dao.MatriculaDAO;
import sga.dao.MatriculaDAOImpl;
import sga.model.Matricula;

/**
 * Matrículas, notas e histórico. Nenhuma regra de negócio é reimplementada aqui:
 * vagas, pré-requisitos, status, média e situação são do banco (procedures, functions e triggers).
 */
public class MatriculaService {

    private final MatriculaDAO matriculaDAO = new MatriculaDAOImpl();

    /** Chama sp_matricular_aluno; se o banco recusar, a mensagem da regra sobe como RegraNegocioException. */
    public Matricula matricular(int idAluno, int idTurma) throws RegraNegocioException {
        Matricula nova = new Matricula(idAluno, idTurma);
        try {
            matriculaDAO.inserir(nova);
            return matriculaDAO.buscarPorId(nova.getIdMatricula());
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    /** N1, N2 e faltas; pode passar null para uma nota ainda não lançada. */
    public Matricula lancarNotas(int idMatricula, Double n1, Double n2, int faltas) throws RegraNegocioException {
        try {
            Matricula m = exigir(matriculaDAO.buscarPorId(idMatricula));
            m.setN1(n1);
            m.setN2(n2);
            m.setFaltas(faltas);
            matriculaDAO.atualizar(m);
            return matriculaDAO.buscarPorId(idMatricula);
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public Matricula lancarExame(int idMatricula, double exame) throws RegraNegocioException {
        try {
            exigir(matriculaDAO.buscarPorId(idMatricula));
            matriculaDAO.lancarExame(idMatricula, exame);
            return matriculaDAO.buscarPorId(idMatricula);
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public List<Matricula> listarPorTurma(int idTurma) throws RegraNegocioException {
        try {
            return matriculaDAO.listarPorTurma(idTurma);
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    /** Histórico ordenado por semestre e, dentro do semestre, por disciplina. */
    public List<Matricula> historicoPorSemestre(int idAluno) throws RegraNegocioException {
        List<Matricula> historico = carregarHistorico(idAluno);
        historico.sort(Comparator.comparing(Matricula::getSemestre)
                .thenComparing(Matricula::getDisciplina));
        return historico;
    }

    /** Histórico da maior para a menor média final (matrículas sem média vão para o fim). */
    public List<Matricula> historicoPorMedia(int idAluno) throws RegraNegocioException {
        List<Matricula> historico = carregarHistorico(idAluno);
        historico.sort(Comparator.comparing(Matricula::getMediaFinal,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return historico;
    }

    private List<Matricula> carregarHistorico(int idAluno) throws RegraNegocioException {
        try {
            return new ArrayList<>(matriculaDAO.listarHistorico(idAluno));
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    private Matricula exigir(Matricula m) throws RegraNegocioException {
        if (m == null) {
            throw new RegraNegocioException("Matrícula não encontrada.");
        }
        return m;
    }
}
