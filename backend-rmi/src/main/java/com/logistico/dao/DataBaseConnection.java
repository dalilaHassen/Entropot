// DatabaseConnection.java
package com.logistico.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/logistico_stock";
    private static final String USER = "postgres";
    private static final String PASSWORD = "";
    
    private static Connection connection = null;
    
    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Connexion BDD établie");
            } catch (ClassNotFoundException | SQLException e) {
                System.err.println("❌ Erreur connexion BDD: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return connection;
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("🔒 Connexion BDD fermée");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}