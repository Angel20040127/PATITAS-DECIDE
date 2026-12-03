package com.patitas.decision;

import com.patitas.model.CasoAnimal;
import com.patitas.model.ConfiguracionModelo;
import com.patitas.model.ResultadoEvaluacion;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PresupuestoSelector {
    private final PrioridadCalculator calculator = new PrioridadCalculator();

    public List<ResultadoEvaluacion> evaluarCasos(List<CasoAnimal> casos, ConfiguracionModelo config) {
        List<ResultadoEvaluacion> emergencias = new ArrayList<>();
        List<ResultadoEvaluacion> ordinarios = new ArrayList<>();

        for (CasoAnimal caso : casos) {
            ResultadoEvaluacion eval = calculator.calcular(caso, config);
            if (caso.isUrgenciaVital()) {
                eval.setEstadoDecision("EMERGENCIA");
                eval.setExplicacion(eval.getExplicacion() + " | [EMERGENCIA VITAL: atención inmediata fuera del ranking]");
                emergencias.add(eval);
            } else {
                ordinarios.add(eval);
            }
        }

        ordinarios.sort(Comparator
                .comparingDouble(ResultadoEvaluacion::getPuntuacion).reversed()
                .thenComparing((ResultadoEvaluacion r) -> r.getCaso().getGravedad(), Comparator.reverseOrder())
                .thenComparingDouble(ResultadoEvaluacion::getCostoAjustado));

        double presupuesto = Math.max(0.0, config.getPresupuestoSemanal());
        double acumulado = 0.0;
        boolean alertaAltaPrioridadEmitida = false;

        for (ResultadoEvaluacion eval : ordinarios) {
            double costo = eval.getCostoAjustado();
            if (presupuesto > 0.0 && (acumulado + costo) <= presupuesto + 1e-6) {
                acumulado += costo;
                eval.setEstadoDecision("CUBIERTO");
                eval.setExplicacion(eval.getExplicacion()
                        + String.format(" | CUBIERTO (acumulado $%.2f / $%.2f)", acumulado, presupuesto));
            } else {
                if (!alertaAltaPrioridadEmitida) {
                    eval.setEstadoDecision("PRIORIDAD_ALTA_SIN_COBERTURA");
                    alertaAltaPrioridadEmitida = true;
                    eval.setExplicacion(eval.getExplicacion()
                            + String.format(" | ALERTA: prioridad alta sin cobertura (costo $%.2f, restante $%.2f)",
                            costo, Math.max(0.0, presupuesto - acumulado)));
                } else {
                    eval.setEstadoDecision("NO_CUBIERTO");
                    eval.setExplicacion(eval.getExplicacion()
                            + String.format(" | NO CUBIERTO por límite de presupuesto ($%.2f)", presupuesto));
                }
            }
        }

        List<ResultadoEvaluacion> resultadoFinal = new ArrayList<>();
        resultadoFinal.addAll(emergencias);
        resultadoFinal.addAll(ordinarios);
        return resultadoFinal;
    }
}