package sga.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre conexões JDBC com o banco "sga".
 * URL, usuário e senha vêm do arquivo config.properties (classpath),
 * assim nenhuma senha fica escrita no código.
 */
public final class ConexaoBD {

    private static final String ARQUIVO = "config.properties";
    private static Properties config;

    private ConexaoBD() {
    }

    private static synchronized Properties carregar() {
        if (config == null) {
            Properties p = new Properties();
            try (InputStream in = ConexaoBD.class.getClassLoader().getResourceAsStream(ARQUIVO)) {
                if (in == null) {
                    throw new IllegalStateException("Arquivo " + ARQUIVO + " não encontrado em src/main/resources. "
                            + "Copie config.properties.example para config.properties e ajuste usuário e senha.");
                }
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new IllegalStateException("Não foi possível ler " + ARQUIVO, e);
            }
            config = p;
        }
        return config;
    }

    /** Cada chamada devolve uma conexão nova; quem chama deve fechá-la (try-with-resources). */
    public static Connection getConexao() throws SQLException {
        Properties p = carregar();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password"));
    }
}
