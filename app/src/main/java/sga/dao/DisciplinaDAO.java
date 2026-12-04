package sga.dao;

import java.sql.SQLException;
import java.util.List;

import sga.model.Disciplina;

public interface DisciplinaDAO extends GenericDAO<Disciplina> {

    void adicionarPreRequisito(int idDisciplina, int idDisciplinaRequisito) throws SQLException;

    List<Disciplina> listarPreRequisitos(int idDisciplina) throws SQLException;
}
