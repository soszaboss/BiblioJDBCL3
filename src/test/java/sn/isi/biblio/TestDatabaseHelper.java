package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Initialise une base H2 en mémoire en mode PostgreSQL à partir des vrais scripts
 * sql/schema-postgres.sql et sql/data.sql pour tester le JDBC pur et les transactions.
 */
public final class TestDatabaseHelper {

    private static final String TEST_URL =
            "jdbc:h2:mem:biblio_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
    private static final String TEST_USER = "sa";
    private static final String TEST_PASS = "";

    private TestDatabaseHelper() {
    }

    public static void initFreshDatabase() throws IOException, SQLException {
        DatabaseConnection.configure(TEST_URL, TEST_USER, TEST_PASS);
        try (Connection cnx = DatabaseConnection.getConnection()) {
            executeSqlFile(cnx, Path.of("sql", "schema-postgres.sql"));
            executeSqlFile(cnx, Path.of("sql", "data.sql"));
        }
    }

    private static void executeSqlFile(Connection cnx, Path filePath) throws IOException, SQLException {
        String content = Files.readString(filePath, StandardCharsets.UTF_8);
        StringBuilder current = new StringBuilder();
        for (String line : content.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                continue;
            }
            current.append(line).append('\n');
            if (trimmed.endsWith(";")) {
                String sql = current.toString().trim();
                sql = sql.substring(0, sql.length() - 1);
                try (Statement st = cnx.createStatement()) {
                    st.execute(sql);
                }
                current.setLength(0);
            }
        }
    }
}
