package com.patitas.model;

public class ResultadoEvaluacion {
    private CasoAnimal caso;
    private double gravedadNorm;
    private double diasNorm;
    private double vulnerabilidadNorm;
    private double riesgoSanitarioNorm;
    private double puntuacion;
    private double costoAjustado;
    private String estadoDecision;
    private String explicacion;

    public CasoAnimal getCaso() { return caso; }
    public void setCaso(CasoAnimal caso) { this.caso = caso; }

    public double getGravedadNorm() { return gravedadNorm; }
    public void setGravedadNorm(double gravedadNorm) { this.gravedadNorm = gravedadNorm; }

    public double getDiasNorm() { return diasNorm; }
    public void setDiasNorm(double diasNorm) { this.diasNorm = diasNorm; }

    public double getVulnerabilidadNorm() { return vulnerabilidadNorm; }
    public void setVulnerabilidadNorm(double vulnerabilidadNorm) { this.vulnerabilidadNorm = vulnerabilidadNorm; }

    public double getRiesgoSanitarioNorm() { return riesgoSanitarioNorm; }
    public void setRiesgoSanitarioNorm(double riesgoSanitarioNorm) { this.riesgoSanitarioNorm = riesgoSanitarioNorm; }

    public double getPuntuacion() { return puntuacion; }
    public void setPuntuacion(double puntuacion) { this.puntuacion = puntuacion; }

    public double getCostoAjustado() { return costoAjustado; }
    public void setCostoAjustado(double costoAjustado) { this.costoAjustado = costoAjustado; }

    public String getEstadoDecision() { return estadoDecision; }
    public void setEstadoDecision(String estadoDecision) { this.estadoDecision = estadoDecision; }

    public String getExplicacion() { return explicacion; }
    public void setExplicacion(String explicacion) { this.explicacion = explicacion; }
}