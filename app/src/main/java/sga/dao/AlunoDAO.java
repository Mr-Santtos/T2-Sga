package sga.dao;

import java.sql.SQLException;

import sga.model.Aluno;

public interface AlunoDAO extends GenericDAO<Aluno> {

    /** Chama a function fn_cr_aluno do banco; null se o aluno ainda não tem matrícula encerrada. */
    Double coeficienteRendimento(int idAluno) throws SQLException;
}
