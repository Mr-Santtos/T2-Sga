package sga.dao;

import java.sql.SQLException;
import java.util.List;

import sga.model.Matricula;

/**
 * Na matrícula as regras ficam no banco:
 *  - inserir   -> sp_matricular_aluno
 *  - atualizar -> sp_lancar_notas
 *  - lancarExame -> sp_lancar_exame
 *  - listarHistorico -> sp_historico_aluno
 * O histórico acadêmico não se apaga: excluir não é suportado.
 */
public interface MatriculaDAO extends GenericDAO<Matricula> {

    void lancarExame(int idMatricula, double exame) throws SQLException;

    List<Matricula> listarHistorico(int idAluno) throws SQLException;

    List<Matricula> listarPorTurma(int idTurma) throws SQLException;
}
