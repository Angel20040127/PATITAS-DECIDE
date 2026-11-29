package com.patitas.decision;

import com.patitas.model.ConfiguracionModelo;
import com.patitas.model.ResultadoEvaluacion;
import java.util.List;

public class IndicadoresService {

    public ResumenIndicadores calcular(List<ResultadoEvaluacion> evaluaciones, ConfiguracionModelo config) {
        ResumenIndicadores res = new ResumenIndicadores();
        int total = evaluaciones.size();
        res.setTotalPendientes(total);
        res.setDatosInsuficientes(total < 3);

        if (total == 0) {
            res.setPresupuestoRestante(Math.max(0.0, config.getPresupuestoSemanal()));
            return res;
        }

        int criticos = 0;
        int cubiertosCount = 0;
        double costoCubierto = 0.0;
        double sumaCostos = 0.0;
        double sumaDias = 0.0;

        for (ResultadoEvaluacion ev : evaluaciones) {
            if (!ev.getCaso().isUrgenciaVital() && ev.getCaso().getGravedad() >= 4) {
                criticos++;
            }
            if ("CUBIERTO".equals(ev.getEstadoDecision())) {
                cubiertosCount++;
                costoCubierto += ev.getCostoAjustado();
            }
            sumaCostos += ev.getCostoAjustado();
            sumaDias += ev.getCaso().getDiasSinAtencion();
        }

        double presupuesto = Math.max(0.0, config.getPresupuestoSemanal());
        double coberturaPct = presupuesto > 0.0 ? (costoCubierto / presupuesto) * 100.0 : 0.0;
        double casosCubiertosPct = (cubiertosCount / (double) total) * 100.0;
        double costoMedio = sumaCostos / total;
        double diasPromedio = sumaDias / total;
        double restante = Math.max(0.0, presupuesto - costoCubierto);

        res.setCasosCriticosPendientes(criticos);
        res.setCoberturaPresupuestoPct(Math.round(coberturaPct * 10.0) / 10.0);
        res.setCasosCubiertosPct(Math.round(casosCubiertosPct * 10.0) / 10.0);
        res.setCostoMedioPorCaso(Math.round(costoMedio * 100.0) / 100.0);
        res.setDiasPromedioSinAtencion(Math.round(diasPromedio * 10.0) / 10.0);
        res.setCostoTotalCubierto(Math.round(costoCubierto * 100.0) / 100.0);
        res.setPresupuestoRestante(Math.round(restante * 100.0) / 100.0);

        return res;
    }
}