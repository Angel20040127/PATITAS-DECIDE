package com.patitas.model;

public class AnomaliaETL {
    private int filaCsv;
    private String idCasoRaw = "";
    private String nombreRaw = "";
    private String especieRaw = "";
    private String edadMesesRaw = "";
    private String gravedadRaw = "";
    private String fechaIngresoRaw = "";
    private String fechaUltimaAtencionRaw = "";
    private String costoEstimadoRaw = "";
    private String vacunadoRaw = "";
    private String esterilizadoRaw = "";
    private String urgenciaVitalRaw = "";
    private String motivoRechazo = "";
    private String columnasInvalidas = "";

    public AnomaliaETL() {
    }

    public AnomaliaETL(int filaCsv, String idCasoRaw, String nombreRaw, String motivoRechazo) {
        this.filaCsv = filaCsv;
        this.idCasoRaw = safe(idCasoRaw);
        this.nombreRaw = safe(nombreRaw);
        this.motivoRechazo = safe(motivoRechazo);
    }

    public AnomaliaETL(
            int filaCsv,
            String idCasoRaw,
            String nombreRaw,
            String motivoRechazo,
            String columnasInvalidas) {
        this(filaCsv, idCasoRaw, nombreRaw, motivoRechazo);
        this.columnasInvalidas = safe(columnasInvalidas);
    }

    public AnomaliaETL(
            int filaCsv,
            String idCasoRaw,
            String nombreRaw,
            String especieRaw,
            String edadMesesRaw,
            String gravedadRaw,
            String fechaIngresoRaw,
            String fechaUltimaAtencionRaw,
            String costoEstimadoRaw,
            String vacunadoRaw,
            String esterilizadoRaw,
            String urgenciaVitalRaw,
            String motivoRechazo,
            String columnasInvalidas) {
        this.filaCsv = filaCsv;
        this.idCasoRaw = safe(idCasoRaw);
        this.nombreRaw = safe(nombreRaw);
        this.especieRaw = safe(especieRaw);
        this.edadMesesRaw = safe(edadMesesRaw);
        this.gravedadRaw = safe(gravedadRaw);
        this.fechaIngresoRaw = safe(fechaIngresoRaw);
        this.fechaUltimaAtencionRaw = safe(fechaUltimaAtencionRaw);
        this.costoEstimadoRaw = safe(costoEstimadoRaw);
        this.vacunadoRaw = safe(vacunadoRaw);
        this.esterilizadoRaw = safe(esterilizadoRaw);
        this.urgenciaVitalRaw = safe(urgenciaVitalRaw);
        this.motivoRechazo = safe(motivoRechazo);
        this.columnasInvalidas = safe(columnasInvalidas);
    }

    private String safe(String val) {
        return val != null ? val : "";
    }

    public int getFilaCsv() { return filaCsv; }
    public void setFilaCsv(int filaCsv) { this.filaCsv = filaCsv; }

    public String getIdCasoRaw() { return idCasoRaw; }
    public void setIdCasoRaw(String idCasoRaw) { this.idCasoRaw = safe(idCasoRaw); }

    public String getNombreRaw() { return nombreRaw; }
    public void setNombreRaw(String nombreRaw) { this.nombreRaw = safe(nombreRaw); }

    public String getEspecieRaw() { return especieRaw; }
    public void setEspecieRaw(String especieRaw) { this.especieRaw = safe(especieRaw); }

    public String getEdadMesesRaw() { return edadMesesRaw; }
    public void setEdadMesesRaw(String edadMesesRaw) { this.edadMesesRaw = safe(edadMesesRaw); }

    public String getGravedadRaw() { return gravedadRaw; }
    public void setGravedadRaw(String gravedadRaw) { this.gravedadRaw = safe(gravedadRaw); }

    public String getFechaIngresoRaw() { return fechaIngresoRaw; }
    public void setFechaIngresoRaw(String fechaIngresoRaw) { this.fechaIngresoRaw = safe(fechaIngresoRaw); }

    public String getFechaUltimaAtencionRaw() { return fechaUltimaAtencionRaw; }
    public void setFechaUltimaAtencionRaw(String fechaUltimaAtencionRaw) { this.fechaUltimaAtencionRaw = safe(fechaUltimaAtencionRaw); }

    public String getCostoEstimadoRaw() { return costoEstimadoRaw; }
    public void setCostoEstimadoRaw(String costoEstimadoRaw) { this.costoEstimadoRaw = safe(costoEstimadoRaw); }

    public String getVacunadoRaw() { return vacunadoRaw; }
    public void setVacunadoRaw(String vacunadoRaw) { this.vacunadoRaw = safe(vacunadoRaw); }

    public String getEsterilizadoRaw() { return esterilizadoRaw; }
    public void setEsterilizadoRaw(String esterilizadoRaw) { this.esterilizadoRaw = safe(esterilizadoRaw); }

    public String getUrgenciaVitalRaw() { return urgenciaVitalRaw; }
    public void setUrgenciaVitalRaw(String urgenciaVitalRaw) { this.urgenciaVitalRaw = safe(urgenciaVitalRaw); }

    public String getMotivoRechazo() { return motivoRechazo; }
    public void setMotivoRechazo(String motivoRechazo) { this.motivoRechazo = safe(motivoRechazo); }

    public String getColumnasInvalidas() { return columnasInvalidas; }
    public void setColumnasInvalidas(String columnasInvalidas) { this.columnasInvalidas = safe(columnasInvalidas); }
}