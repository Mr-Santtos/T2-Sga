package sga.service;

import java.sql.SQLException;
import java.util.List;

import sga.dao.AlunoDAO;
import sga.dao.AlunoDAOImpl;
import sga.dao.TurmaDAO;
import sga.dao.TurmaDAOImpl;
import sga.model.DesempenhoTurma;
import sga.model.LotacaoTurma;

/** Relatórios: só consulta as views e functions do banco. */
public class RelatorioService {

    private final TurmaDAO turmaDAO = new TurmaDAOImpl();
    private final AlunoDAO alunoDAO = new AlunoDAOImpl();

    public List<LotacaoTurma> lotacaoDasTurmas() throws RegraNegocioException {
        try {
            return turmaDAO.listarLotacao();
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public List<DesempenhoTurma> desempenhoDasTurmas() throws RegraNegocioException {
        try {
            return turmaDAO.listarDesempenho();
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    /** Coeficiente de rendimento (fn_cr_aluno); null se o aluno ainda não tem disciplina encerrada. */
    public Double coeficienteRendimento(int idAluno) throws RegraNegocioException {
        try {
            return alunoDAO.coeficienteRendimento(idAluno);
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }
}
