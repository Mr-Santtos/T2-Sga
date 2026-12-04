package sga.dao;

import java.sql.SQLException;
import java.util.List;

import sga.model.DesempenhoTurma;
import sga.model.LotacaoTurma;
import sga.model.Turma;

public interface TurmaDAO extends GenericDAO<Turma> {

    /** Lê a view vw_turmas_lotacao. */
    List<LotacaoTurma> listarLotacao() throws SQLException;

    /** Lê a view vw_desempenho_turma. */
    List<DesempenhoTurma> listarDesempenho() throws SQLException;
}
