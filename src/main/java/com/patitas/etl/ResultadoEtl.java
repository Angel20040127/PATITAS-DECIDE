package com.patitas.etl;

import com.patitas.model.AnomaliaETL;
import com.patitas.model.CasoAnimal;
import java.util.ArrayList;
import java.util.List;

public class ResultadoEtl {
    private int idCarga;
    private String nombreArchivo;
    private int totalLeidos;
    private int totalValidos;
    private int totalRechazados;
    private List<CasoAnimal> casosValidos = new ArrayList<>();
    private List<AnomaliaETL> anomalias = new ArrayList<>();

    public ResultadoEtl() {
    }

    public ResultadoEtl(
            int idCarga,
            String nombreArchivo,
            int totalLeidos,
            int totalValidos,
            int totalRechazados,
            List<AnomaliaETL> anomalias) {
        this.idCarga = idCarga;
        this.nombreArchivo = nombreArchivo;
        this.totalLeidos = totalLeidos;
        this.totalValidos = totalValidos;
        this.totalRechazados = totalRechazados;
        this.anomalias = anomalias != null ? anomalias : new ArrayList<>();
    }

    public int getIdCarga() { return idCarga; }
    public void setIdCarga(int idCarga) { this.idCarga = idCarga; }

    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }

    public int getTotalLeidos() { return totalLeidos; }
    public void setTotalLeidos(int totalLeidos) { this.totalLeidos = totalLeidos; }

    public int getTotalValidos() { return totalValidos; }
    public void setTotalValidos(int totalValidos) { this.totalValidos = totalValidos; }

    public int getTotalRechazados() { return totalRechazados; }
    public void setTotalRechazados(int totalRechazados) { this.totalRechazados = totalRechazados; }

    public List<CasoAnimal> getCasosValidos() { return casosValidos; }
    public void setCasosValidos(List<CasoAnimal> casosValidos) { this.casosValidos = casosValidos; }

    public List<AnomaliaETL> getAnomalias() { return anomalias; }
    public void setAnomalias(List<AnomaliaETL> anomalias) { this.anomalias = anomalias; }
}