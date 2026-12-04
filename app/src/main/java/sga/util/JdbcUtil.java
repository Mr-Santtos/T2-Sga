package sga.util;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/** Pequenos auxiliares para colunas que aceitam NULL (n1, n2, exame...). */
public final class JdbcUtil {

    private JdbcUtil() {
    }

    public static Double getDoubleOuNull(ResultSet rs, String coluna) throws SQLException {
        double valor = rs.getDouble(coluna);
        return rs.wasNull() ? null : valor;
    }

    /** Funciona para PreparedStatement e CallableStatement (que é um PreparedStatement). */
    public static void setDoubleOuNull(PreparedStatement ps, int indice, Double valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.DECIMAL);
        } else {
            ps.setDouble(indice, valor);
        }
    }
}
