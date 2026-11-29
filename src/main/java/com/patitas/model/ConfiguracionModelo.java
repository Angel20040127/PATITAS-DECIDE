package com.patitas.model;

public class ConfiguracionModelo {
    private double pesoGravedad = 0.40;
    private double pesoDiasSinAtencion = 0.25;
    private double pesoVulnerabilidad = 0.20;
    private double pesoRiesgoSanitario = 0.15;
    private double presupuestoSemanal = 2500.0;
    private double factorCosto = 1.0;

    public double getPesoGravedad() { return pesoGravedad; }
    public void setPesoGravedad(double pesoGravedad) { this.pesoGravedad = pesoGravedad; }

    public double getPesoDiasSinAtencion() { return pesoDiasSinAtencion; }
    public void setPesoDiasSinAtencion(double pesoDiasSinAtencion) { this.pesoDiasSinAtencion = pesoDiasSinAtencion; }

    public double getPesoVulnerabilidad() { return pesoVulnerabilidad; }
    public void setPesoVulnerabilidad(double pesoVulnerabilidad) { this.pesoVulnerabilidad = pesoVulnerabilidad; }

    public double getPesoRiesgoSanitario() { return pesoRiesgoSanitario; }
    public void setPesoRiesgoSanitario(double pesoRiesgoSanitario) { this.pesoRiesgoSanitario = pesoRiesgoSanitario; }

    public double getPresupuestoSemanal() { return presupuestoSemanal; }
    public void setPresupuestoSemanal(double presupuestoSemanal) { this.presupuestoSemanal = presupuestoSemanal; }

    public double getFactorCosto() { return factorCosto; }
    public void setFactorCosto(double factorCosto) { this.factorCosto = factorCosto; }
}