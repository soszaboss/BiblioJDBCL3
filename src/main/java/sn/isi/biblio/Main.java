package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.ui.ConsoleTheme;
import sn.isi.biblio.ui.InputHelper;
import sn.isi.biblio.ui.MainMenu;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        // Assure le rendu UTF-8 propre des cadres Unicode et accents sous Windows/Linux/macOS
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        try (Connection testConnection = DatabaseConnection.getConnection()) {
            if (!testConnection.isValid(3)) {
                ConsoleTheme.printErrorBox(
                        "CONNEXION BASE DE DONNÉES INVALIDE",
                        "La base de données ne répond pas. Vérifiez db.properties et votre serveur SQL."
                );
                return;
            }
        } catch (DaoException | SQLException ex) {
            ConsoleTheme.printErrorBox(
                    "IMPOSSIBLE DE SE CONNECTER À LA BASE DE DONNÉES",
                    ConsoleTheme.truncate(ex.getMessage(), 72),
                    "Vérifiez que PostgreSQL/MySQL est démarré (docker compose up -d)",
                    "et que src/main/resources/db.properties est correctement configuré."
            );
            return;
        }

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            InputHelper input = new InputHelper(scanner);
            MainMenu mainMenu = new MainMenu(input);
            mainMenu.start();
        }
    }
}
