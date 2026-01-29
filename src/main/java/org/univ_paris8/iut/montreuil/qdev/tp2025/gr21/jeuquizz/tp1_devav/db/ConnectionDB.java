package org.univ_paris8.iut.montreuil.qdev.tp2025.gr21.jeuquizz.tp1_devav.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Connexion à la base PostgreSQL MasterAnnonce (singleton).
 * Exercice 4 / TP AIR #1 – adapter url, user, passwd selon votre installation.
 */
public class ConnectionDB {

    // Adapter port (5432 par défaut, TP annexe utilise 5433), user et passwd selon votre installation
    private String url = "jdbc:postgresql://localhost:5432/MasterAnnonce";
    private String user = "postgres";
    private String passwd = "postgres";

    private static Connection connect;

    private ConnectionDB() throws ClassNotFoundException {
        try {
            Class.forName("org.postgresql.Driver");
            connect = DriverManager.getConnection(url, user, passwd);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retourne l'instance de connexion (créée si nécessaire).
     * Recrée la connexion si elle a été fermée (ex. timeout PostgreSQL).
     */
    public static synchronized Connection getInstance() throws ClassNotFoundException {
        if (connect == null || isClosedOrInvalid(connect)) {
            connect = null;
            new ConnectionDB();
        }
        return connect;
    }

    private static boolean isClosedOrInvalid(Connection c) {
        try {
            return c == null || c.isClosed() || !c.isValid(2);
        } catch (SQLException e) {
            return true;
        }
    }
}
