package com.patitas.db;

import com.patitas.model.AnomaliaETL;
import com.patitas.model.CasoAnimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CasoRepository {

    public int registrarCargaEtl(String nombreArchivo, int leidos, int validos, int rechazados) {
        String sql = "INSERT INTO cargas_etl (nombre_archivo, fecha_carga, total_leidos, total_validos, total_rechazados) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, nombreArchivo);
            pstmt.setString(2, LocalDateTime.now().toString());
            pstmt.setInt(3, leidos);
            pstmt.setInt(4, validos);
            pstmt.setInt(5, rechazados);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error registrando carga ETL: " + e.getMessage(), e);
        }
        return -1;
    }

    public void guardarCasosValidos(List<CasoAnimal> casos, boolean reemplazarAnteriores) {
        String sqlDelete = "DELETE FROM casos_validos";
        String sqlInsert = """
                INSERT OR REPLACE INTO casos_validos (
                    id_caso, nombre, especie, edad_meses, gravedad, fecha_ingreso,
                    fecha_ultima_atencion, dias_sin_atencion, costo_estimado,
                    vacunado, esterilizado, urgencia_vital, atendido
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);
            if (reemplazarAnteriores) {
                try (Statement st = conn.createStatement()) {
                    st.execute(sqlDelete);
                }
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                for (CasoAnimal c : casos) {
                    pstmt.setInt(1, c.getIdCaso());
                    pstmt.setString(2, c.getNombre());
                    pstmt.setString(3, c.getEspecie());
                    pstmt.setInt(4, c.getEdadMeses());
                    pstmt.setInt(5, c.getGravedad());
                    pstmt.setString(6, c.getFechaIngreso().toString());
                    pstmt.setString(7, c.getFechaUltimaAtencion().toString());
                    pstmt.setInt(8, c.getDiasSinAtencion());
                    pstmt.setDouble(9, c.getCostoEstimado());
                    pstmt.setInt(10, c.isVacunado() ? 1 : 0);
                    pstmt.setInt(11, c.isEsterilizado() ? 1 : 0);
                    pstmt.setInt(12, c.isUrgenciaVital() ? 1 : 0);
                    pstmt.setInt(13, c.isAtendido() ? 1 : 0);
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando casos válidos: " + e.getMessage(), e);
        }
    }

    public void guardarAnomalias(int idCarga, List<AnomaliaETL> anomalias) {
        String sql = "INSERT INTO anomalias_etl (id_carga, fila_csv, id_caso_raw, nombre_raw, motivo_rechazo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (AnomaliaETL a : anomalias) {
                pstmt.setInt(1, idCarga);
                pstmt.setInt(2, a.getFilaCsv());
                pstmt.setString(3, a.getIdCasoRaw());
                pstmt.setString(4, a.getNombreRaw());
                pstmt.setString(5, a.getMotivoRechazo());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando anomalías ETL: " + e.getMessage(), e);
        }
    }

    public List<CasoAnimal> obtenerCasosPendientes() {
        List<CasoAnimal> lista = new ArrayList<>();
        String sql = "SELECT * FROM casos_validos WHERE atendido = 0";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CasoAnimal c = new CasoAnimal(
                        rs.getInt("id_caso"),
                        rs.getString("nombre"),
                        rs.getString("especie"),
                        rs.getInt("edad_meses"),
                        rs.getInt("gravedad"),
                        LocalDate.parse(rs.getString("fecha_ingreso")),
                        LocalDate.parse(rs.getString("fecha_ultima_atencion")),
                        rs.getInt("dias_sin_atencion"),
                        rs.getDouble("costo_estimado"),
                        rs.getInt("vacunado") == 1,
                        rs.getInt("esterilizado") == 1,
                        rs.getInt("urgencia_vital") == 1,
                        rs.getInt("atendido") == 1
                );
                lista.add(c);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error leyendo casos pendientes: " + e.getMessage(), e);
        }
        return lista;
    }
}