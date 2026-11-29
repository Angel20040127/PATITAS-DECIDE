package com.patitas.decision;

public class ResumenIndicadores {
    private int totalPendientes;
    private int casosCriticosPendientes;
    private double coberturaPresupuestoPct;
    private double casosCubiertosPct;
    private double costoMedioPorCaso;
    private double diasPromedioSinAtencion;
    private double costoTotalCubierto;
    private double presupuestoRestante;
    private boolean datosInsuficientes;

    public int getTotalPendientes() { return totalPendientes; }
    public void setTotalPendientes(int totalPendientes) { this.totalPendientes = totalPendientes; }

    public int getCasosCriticosPendientes() { return casosCriticosPendientes; }
    public void setCasosCriticosPendientes(int casosCriticosPendientes) { this.casosCriticosPendientes = casosCriticosPendientes; }

    public double getCoberturaPresupuestoPct() { return coberturaPresupuestoPct; }
    public void setCoberturaPresupuestoPct(double coberturaPresupuestoPct) { this.coberturaPresupuestoPct = coberturaPresupuestoPct; }

    public double getCasosCubiertosPct() { return casosCubiertosPct; }
    public void setCasosCubiertosPct(double casosCubiertosPct) { this.casosCubiertosPct = casosCubiertosPct; }

    public double getCostoMedioPorCaso() { return costoMedioPorCaso; }
    public void setCostoMedioPorCaso(double costoMedioPorCaso) { this.costoMedioPorCaso = costoMedioPorCaso; }

    public double getDiasPromedioSinAtencion() { return diasPromedioSinAtencion; }
    public void setDiasPromedioSinAtencion(double diasPromedioSinAtencion) { this.diasPromedioSinAtencion = diasPromedioSinAtencion; }

    public double getCostoTotalCubierto() { return costoTotalCubierto; }
    public void setCostoTotalCubierto(double costoTotalCubierto) { this.costoTotalCubierto = costoTotalCubierto; }

    public double getPresupuestoRestante() { return presupuestoRestante; }
    public void setPresupuestoRestante(double presupuestoRestante) { this.presupuestoRestante = presupuestoRestante; }

    public boolean isDatosInsuficientes() { return datosInsuficientes; }
    public void setDatosInsuficientes(boolean datosInsuficientes) { this.datosInsuficientes = datosInsuficientes; }
}