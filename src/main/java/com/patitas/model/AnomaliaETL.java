package com.patitas.model;

public class AnomaliaETL {
    private int filaCsv;
    private String idCasoRaw;
    private String nombreRaw;
    private String motivoRechazo;

    public AnomaliaETL(int filaCsv, String idCasoRaw, String nombreRaw, String motivoRechazo) {
        this.filaCsv = filaCsv;
        this.idCasoRaw = idCasoRaw;
        this.nombreRaw = nombreRaw;
        this.motivoRechazo = motivoRechazo;
    }

    public int getFilaCsv() { return filaCsv; }
    public void setFilaCsv(int filaCsv) { this.filaCsv = filaCsv; }

    public String getIdCasoRaw() { return idCasoRaw; }
    public void setIdCasoRaw(String idCasoRaw) { this.idCasoRaw = idCasoRaw; }

    public String getNombreRaw() { return nombreRaw; }
    public void setNombreRaw(String nombreRaw) { this.nombreRaw = nombreRaw; }

    public String getMotivoRechazo() { return motivoRechazo; }
    public void setMotivoRechazo(String motivoRechazo) { this.motivoRechazo = motivoRechazo; }
}