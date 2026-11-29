package com.patitas.model;

import java.time.LocalDate;

public class CasoAnimal {
    private int idCaso;
    private String nombre;
    private String especie;
    private int edadMeses;
    private int gravedad;
    private LocalDate fechaIngreso;
    private LocalDate fechaUltimaAtencion;
    private int diasSinAtencion;
    private double costoEstimado;
    private boolean vacunado;
    private boolean esterilizado;
    private boolean urgenciaVital;
    private boolean atendido;

    public CasoAnimal() {
    }

    public CasoAnimal(int idCaso, String nombre, String especie, int edadMeses, int gravedad,
                      LocalDate fechaIngreso, LocalDate fechaUltimaAtencion, int diasSinAtencion,
                      double costoEstimado, boolean vacunado, boolean esterilizado,
                      boolean urgenciaVital, boolean atendido) {
        this.idCaso = idCaso;
        this.nombre = nombre;
        this.especie = especie;
        this.edadMeses = edadMeses;
        this.gravedad = gravedad;
        this.fechaIngreso = fechaIngreso;
        this.fechaUltimaAtencion = fechaUltimaAtencion;
        this.diasSinAtencion = diasSinAtencion;
        this.costoEstimado = costoEstimado;
        this.vacunado = vacunado;
        this.esterilizado = esterilizado;
        this.urgenciaVital = urgenciaVital;
        this.atendido = atendido;
    }

    public int getIdCaso() { return idCaso; }
    public void setIdCaso(int idCaso) { this.idCaso = idCaso; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }

    public int getEdadMeses() { return edadMeses; }
    public void setEdadMeses(int edadMeses) { this.edadMeses = edadMeses; }

    public int getGravedad() { return gravedad; }
    public void setGravedad(int gravedad) { this.gravedad = gravedad; }

    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public LocalDate getFechaUltimaAtencion() { return fechaUltimaAtencion; }
    public void setFechaUltimaAtencion(LocalDate fechaUltimaAtencion) { this.fechaUltimaAtencion = fechaUltimaAtencion; }

    public int getDiasSinAtencion() { return diasSinAtencion; }
    public void setDiasSinAtencion(int diasSinAtencion) { this.diasSinAtencion = diasSinAtencion; }

    public double getCostoEstimado() { return costoEstimado; }
    public void setCostoEstimado(double costoEstimado) { this.costoEstimado = costoEstimado; }

    public boolean isVacunado() { return vacunado; }
    public void setVacunado(boolean vacunado) { this.vacunado = vacunado; }

    public boolean isEsterilizado() { return esterilizado; }
    public void setEsterilizado(boolean esterilizado) { this.esterilizado = esterilizado; }

    public boolean isUrgenciaVital() { return urgenciaVital; }
    public void setUrgenciaVital(boolean urgenciaVital) { this.urgenciaVital = urgenciaVital; }

    public boolean isAtendido() { return atendido; }
    public void setAtendido(boolean atendido) { this.atendido = atendido; }
}