/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.conexion;

/**
 *
 * @author Jessica
 */
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class ConexionSQLite {
    private static final String DEFAULT_URL = "jdbc:sqlite:inventaplus.db";
    private static String urlActual = DEFAULT_URL;

    private ConexionSQLite() {
    }

    public static void configurarUrl(String nuevaUrl) {
        urlActual = (nuevaUrl == null || nuevaUrl.isBlank()) ? DEFAULT_URL : nuevaUrl;
    }

    public static void restaurarUrlPorDefecto() {
        urlActual = DEFAULT_URL;
    }

    public static Connection obtenerConexion() throws SQLException {
        Connection conn = DriverManager.getConnection(urlActual);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void inicializarBaseDatos() throws SQLException {
        try (Connection conn = obtenerConexion();
             InputStream is = ConexionSQLite.class.getResourceAsStream("/sql/inventaplus.sql")) {

            if (is == null) {
                throw new SQLException("No se encontró el script /sql/inventaplus.sql en resources.");
            }

            String scriptSql = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines()
                    .filter(linea -> !linea.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));

            String[] sentencias = scriptSql.split(";");
            try (Statement stmt = conn.createStatement()) {
                for (String sql : sentencias) {
                    String limpia = sql.trim();
                    if (!limpia.isEmpty()) {
                        stmt.execute(limpia);
                    }
                }
            }
        } catch (Exception e) {
            throw new SQLException("Error al inicializar la base de datos: " + e.getMessage(), e);
        }
    }
}