package com.patitas.decision;

import com.patitas.model.CasoAnimal;
import com.patitas.model.ConfiguracionModelo;
import com.patitas.model.ResultadoEvaluacion;
import java.util.List;
import java.util.Locale;

public class EscenarioService {
    private final PresupuestoSelector selector = new PresupuestoSelector();
    private final IndicadoresService indicadoresService = new IndicadoresService();

    public String compararEscenarios(List<CasoAnimal> casos, ConfiguracionModelo baseConfig, double presupuestoBase) {
        ConfiguracionModelo esc1 = copiarConfig(baseConfig);
        esc1.setPresupuestoSemanal(presupuestoBase);
        esc1.setFactorCosto(1.0);

        ConfiguracionModelo esc2 = copiarConfig(baseConfig);
        esc2.setPresupuestoSemanal(presupuestoBase + 1000.0);
        esc2.setFactorCosto(1.0);

        ConfiguracionModelo esc3 = copiarConfig(baseConfig);
        esc3.setPresupuestoSemanal(presupuestoBase);
        esc3.setFactorCosto(1.2);

        StringBuilder sb = new StringBuilder();
        sb.append(formatearBloque("1. ESCENARIO BASE", presupuestoBase, 1.0, casos, esc1));
        sb.append("\n============================================================\n\n");
        sb.append(formatearBloque("2. MÁS PRESUPUESTO (+$1,000)", presupuestoBase + 1000.0, 1.0, casos, esc2));
        sb.append("\n============================================================\n\n");
        sb.append(formatearBloque("3. COSTOS +20% (Factor 1.2)", presupuestoBase, 1.2, casos, esc3));
        return sb.toString();
    }

    private String formatearBloque(String titulo, double presupuesto, double factor,
                                  List<CasoAnimal> casos, ConfiguracionModelo cfg) {
        List<ResultadoEvaluacion> evals = selector.evaluarCasos(casos, cfg);
        ResumenIndicadores ind = indicadoresService.calcular(evals, cfg);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "%s | Presupuesto: $%.2f | Factor costo: %.2f%n",
                titulo, presupuesto, factor));
        sb.append(String.format(Locale.US, "Cobertura presupuesto: %.1f%% | Casos cubiertos: %.1f%% | Restante: $%.2f%n",
                ind.getCoberturaPresupuestoPct(), ind.getCasosCubiertosPct(), ind.getPresupuestoRestante()));
        sb.append("Detalle por caso:\n");

        for (ResultadoEvaluacion ev : evals) {
            sb.append(String.format(Locale.US, "  - #%d %-10s | Punt: %5.1f | Costo: $%7.2f | %s%n",
                    ev.getCaso().getIdCaso(), ev.getCaso().getNombre(),
                    ev.getPuntuacion(), ev.getCostoAjustado(), ev.getEstadoDecision()));
        }
        return sb.toString();
    }

    private ConfiguracionModelo copiarConfig(ConfiguracionModelo origen) {
        ConfiguracionModelo copia = new ConfiguracionModelo();
        copia.setPesoGravedad(origen.getPesoGravedad());
        copia.setPesoDiasSinAtencion(origen.getPesoDiasSinAtencion());
        copia.setPesoVulnerabilidad(origen.getPesoVulnerabilidad());
        copia.setPesoRiesgoSanitario(origen.getPesoRiesgoSanitario());
        copia.setPresupuestoSemanal(origen.getPresupuestoSemanal());
        copia.setFactorCosto(origen.getFactorCosto());
        return copia;
    }
}