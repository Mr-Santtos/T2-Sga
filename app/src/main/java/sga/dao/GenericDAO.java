package sga.dao;

import java.sql.SQLException;
import java.util.List;

/** Contrato comum de acesso a dados: uma interface genérica, uma implementação por entidade. */
public interface GenericDAO<T> {

    void inserir(T entidade) throws SQLException;

    void atualizar(T entidade) throws SQLException;

    void excluir(int id) throws SQLException;

    T buscarPorId(int id) throws SQLException;

    List<T> listarTodos() throws SQLException;
}
