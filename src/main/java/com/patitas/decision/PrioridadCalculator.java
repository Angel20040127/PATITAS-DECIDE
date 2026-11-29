package com.patitas.decision;

import com.patitas.model.CasoAnimal;
import com.patitas.model.ConfiguracionModelo;
import com.patitas.model.ResultadoEvaluacion;
import java.util.Locale;

public class PrioridadCalculator {

    public ResultadoEvaluacion calcular(CasoAnimal caso, ConfiguracionModelo config) {
        double gravedadNorm = ((caso.getGravedad() - 1) / 4.0) * 100.0;

        int diasLimitados = Math.min(Math.max(caso.getDiasSinAtencion(), 0), 30);
        double diasNorm = (diasLimitados / 30.0) * 100.0;

        double vulnerabilidadNorm = calcularVulnerabilidad(caso.getEdadMeses());

        double riesgoSanitarioNorm = (caso.isVacunado() ? 0.0 : 60.0)
                + (caso.isEsterilizado() ? 0.0 : 40.0);

        double puntuacion = config.getPesoGravedad() * gravedadNorm
                + config.getPesoDiasSinAtencion() * diasNorm
                + config.getPesoVulnerabilidad() * vulnerabilidadNorm
                + config.getPesoRiesgoSanitario() * riesgoSanitarioNorm;

        double puntuacionRedondeada = Math.round(puntuacion * 10.0) / 10.0;
        double costoAjustado = caso.getCostoEstimado() * config.getFactorCosto();

        ResultadoEvaluacion res = new ResultadoEvaluacion();
        res.setCaso(caso);
        res.setGravedadNorm(Math.round(gravedadNorm * 10.0) / 10.0);
        res.setDiasNorm(Math.round(diasNorm * 10.0) / 10.0);
        res.setVulnerabilidadNorm(Math.round(vulnerabilidadNorm * 10.0) / 10.0);
        res.setRiesgoSanitarioNorm(Math.round(riesgoSanitarioNorm * 10.0) / 10.0);
        res.setPuntuacion(puntuacionRedondeada);
        res.setCostoAjustado(costoAjustado);

        String explicacion = String.format(
                Locale.US,
                "Caso #%d (%s): gravedad=%d (%.1f, peso %.2f), días=%d (min 30 -> %.1f, peso %.2f), "
                + "edad=%d meses (%.1f, peso %.2f), riesgoSanitario=%.1f (peso %.2f) => puntuación=%.1f, costo=$%.2f",
                caso.getIdCaso(), caso.getNombre(),
                caso.getGravedad(), res.getGravedadNorm(), config.getPesoGravedad(),
                caso.getDiasSinAtencion(), res.getDiasNorm(), config.getPesoDiasSinAtencion(),
                caso.getEdadMeses(), res.getVulnerabilidadNorm(), config.getPesoVulnerabilidad(),
                res.getRiesgoSanitarioNorm(), config.getPesoRiesgoSanitario(),
                res.getPuntuacion(), costoAjustado
        );
        res.setExplicacion(explicacion);

        return res;
    }

    private double calcularVulnerabilidad(int edadMeses) {
        if (edadMeses < 6 || edadMeses > 120) {
            return 100.0;
        }
        if ((edadMeses >= 6 && edadMeses <= 12) || (edadMeses >= 84 && edadMeses <= 120)) {
            return 50.0;
        }
        return 0.0;
    }
}