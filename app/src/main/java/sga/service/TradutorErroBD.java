package sga.service;

import java.sql.SQLException;

/**
 * Converte SQLException em RegraNegocioException.
 * Os erros lançados pelo banco com SIGNAL SQLSTATE '45000' já trazem a mensagem da regra
 * (RN05, RN06, RN07, RN09...), então ela é repassada como está.
 */
final class TradutorErroBD {

    private static final int ERRO_SIGNAL_PADRAO = 1644;

    private TradutorErroBD() {
    }

    static RegraNegocioException traduzir(SQLException e) {
        if ("45000".equals(e.getSQLState()) || e.getErrorCode() == ERRO_SIGNAL_PADRAO) {
            return new RegraNegocioException(e.getMessage(), e);
        }
        switch (e.getErrorCode()) {
            case 1062:
                return new RegraNegocioException(
                        "Registro duplicado: já existe um cadastro com o mesmo CPF, e-mail, RA ou nome.", e);
            case 1452:
                return new RegraNegocioException(
                        "Referência inválida: o curso, disciplina, professor, aluno ou turma informado não existe.", e);
            case 1451:
                return new RegraNegocioException(
                        "Não é possível excluir: existem registros vinculados a este item.", e);
            case 1264:
                return new RegraNegocioException(
                        "Valor numérico fora da faixa permitida (notas vão de 0 a 10).", e);
            case 1406:
                return new RegraNegocioException(
                        "Texto longo demais para o campo (verifique nome, RA, CPF ou e-mail).", e);
            case 3819:
                return new RegraNegocioException(
                        "Valor fora do permitido pelo banco (" + e.getMessage() + ").", e);
            default:
                return new RegraNegocioException("Erro de banco de dados: " + e.getMessage(), e);
        }
    }
}
