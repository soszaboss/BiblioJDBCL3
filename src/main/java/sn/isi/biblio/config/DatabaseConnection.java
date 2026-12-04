package sn.isi.biblio.config;

import sn.isi.biblio.exception.DaoException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Classe centralisée de connexion JDBC.
 * Lit les paramètres depuis src/main/resources/db.properties (jamais en dur dans le code).
 */
public final class DatabaseConnection {

    private static final String PROPERTIES_FILE = "db.properties";

    private static String url;
    private static String user;
    private static String password;
    private static boolean initialized = false;

    private DatabaseConnection() {
        // Classe utilitaire
    }

    private static synchronized void loadPropertiesIfNeeded() {
        if (initialized) {
            return;
        }
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in == null) {
                throw new DaoException(
                        "Fichier de configuration '" + PROPERTIES_FILE + "' introuvable dans src/main/resources/. "
                                + "Copiez db.properties.example vers db.properties et renseignez vos identifiants.");
            }
            props.load(in);
        } catch (IOException ex) {
            throw new DaoException("Impossible de lire le fichier " + PROPERTIES_FILE, ex);
        }

        url = requireProperty(props, "db.url");
        user = requireProperty(props, "db.user");
        password = props.getProperty("db.password", "");
        initialized = true;
    }

    private static String requireProperty(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new DaoException("Propriété obligatoire manquante dans " + PROPERTIES_FILE + " : " + key);
        }
        return value.trim();
    }

    /**
     * Ouvre une nouvelle connexion JDBC vers la base configurée.
     */
    public static Connection getConnection() throws SQLException {
        loadPropertiesIfNeeded();
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Retourne l'URL JDBC active (utile pour l'affichage du SGBD dans l'en-tête).
     */
    public static String getDatabaseLabel() {
        loadPropertiesIfNeeded();
        if (url.startsWith("jdbc:postgresql:")) {
            return "PostgreSQL";
        }
        if (url.startsWith("jdbc:mysql:")) {
            return "MySQL";
        }
        if (url.startsWith("jdbc:h2:")) {
            return "H2 (Test)";
        }
        return "JDBC";
    }

    /**
     * Permet de surcharger la configuration JDBC (utilisé par les tests JUnit).
     */
    public static synchronized void configure(String customUrl, String customUser, String customPassword) {
        url = customUrl;
        user = customUser;
        password = customPassword;
        initialized = true;
    }

    /**
     * Réinitialise la configuration pour recharger db.properties au prochain appel.
     */
    public static synchronized void reset() {
        url = null;
        user = null;
        password = null;
        initialized = false;
    }
}
