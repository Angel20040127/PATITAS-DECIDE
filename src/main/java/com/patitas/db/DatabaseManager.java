package com.patitas.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_FOLDER = "data";
    private static final String DB_URL = "jdbc:sqlite:data/patitas_decide.db";

    public static Connection getConnection() throws SQLException {
        File folder = new File(DB_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        return DriverManager.getConnection(DB_URL);
    }

    public static void inicializarBaseDatos() {
        String sqlCargas = """
                CREATE TABLE IF NOT EXISTS cargas_etl (
                    id_carga INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre_archivo TEXT NOT NULL,
                    fecha_carga TEXT NOT NULL,
                    total_leidos INTEGER NOT NULL,
                    total_validos INTEGER NOT NULL,
                    total_rechazados INTEGER NOT NULL
                );
                """;

        String sqlCasos = """
                CREATE TABLE IF NOT EXISTS casos_validos (
                    id_caso INTEGER PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    especie TEXT NOT NULL,
                    edad_meses INTEGER NOT NULL,
                    gravedad INTEGER NOT NULL,
                    fecha_ingreso TEXT NOT NULL,
                    fecha_ultima_atencion TEXT NOT NULL,
                    dias_sin_atencion INTEGER NOT NULL,
                    costo_estimado REAL NOT NULL,
                    vacunado INTEGER NOT NULL,
                    esterilizado INTEGER NOT NULL,
                    urgencia_vital INTEGER NOT NULL,
                    atendido INTEGER NOT NULL DEFAULT 0
                );
                """;

        String sqlAnomalias = """
                CREATE TABLE IF NOT EXISTS anomalias_etl (
                    id_anomalia INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_carga INTEGER NOT NULL,
                    fila_csv INTEGER NOT NULL,
                    id_caso_raw TEXT,
                    nombre_raw TEXT,
                    motivo_rechazo TEXT NOT NULL,
                    FOREIGN KEY (id_carga) REFERENCES cargas_etl(id_carga)
                );
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlCargas);
            stmt.execute(sqlCasos);
            stmt.execute(sqlAnomalias);
        } catch (SQLException e) {
            throw new RuntimeException("Error inicializando SQLite: " + e.getMessage(), e);
        }
    }
}