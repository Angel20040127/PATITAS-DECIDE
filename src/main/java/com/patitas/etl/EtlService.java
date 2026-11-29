package com.patitas.etl;

import com.patitas.db.CasoRepository;
import com.patitas.model.AnomaliaETL;
import com.patitas.model.CasoAnimal;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EtlService {
    private final CasoRepository casoRepository;

    public EtlService(CasoRepository casoRepository) {
        this.casoRepository = casoRepository;
    }

    public ResultadoEtl procesarCsv(File archivoCsv, boolean reemplazarAnteriores) {
        return procesarCsv(archivoCsv, LocalDate.now(), reemplazarAnteriores);
    }

    public ResultadoEtl procesarCsv(File archivoCsv, LocalDate fechaCorte, boolean reemplazarAnteriores) {
        if (archivoCsv == null || !archivoCsv.exists() || !archivoCsv.isFile()) {
            throw new IllegalArgumentException("El archivo CSV no existe o no es válido.");
        }

        ResultadoEtl resultado = new ResultadoEtl();
        resultado.setNombreArchivo(archivoCsv.getName());

        Set<Integer> idsVistos = new HashSet<>();
        List<CasoAnimal> validos = new ArrayList<>();
        List<AnomaliaETL> anomalias = new ArrayList<>();

        int totalLeidos = 0;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivoCsv), StandardCharsets.UTF_8))) {

            String linea;
            int numeroFila = 0;
            boolean encabezadoValidado = false;

            while ((linea = br.readLine()) != null) {
                numeroFila++;

                // Omitir BOM UTF-8 si existe en la primera línea
                if (numeroFila == 1 && linea.startsWith("\uFEFF")) {
                    linea = linea.substring(1);
                }

                // Saltar líneas completamente vacías
                if (linea.trim().isEmpty()) {
                    continue;
                }

                // Validar encabezado en la primera línea no vacía
                if (!encabezadoValidado) {
                    validarEncabezado(linea);
                    encabezadoValidado = true;
                    continue;
                }

                totalLeidos++;
                String[] cols = linea.split(",", -1);

                String idRaw = obtenerColumna(cols, 0);
                String nombreRaw = obtenerColumna(cols, 1);

                if (cols.length < 11) {
                    anomalias.add(new AnomaliaETL(
                            numeroFila, idRaw, nombreRaw,
                            "Número de columnas insuficiente (se esperan 11 columnas)"
                    ));
                    continue;
                }

                String especieRaw = obtenerColumna(cols, 2);
                String edadRaw = obtenerColumna(cols, 3);
                String gravedadRaw = obtenerColumna(cols, 4);
                String fechaIngresoRaw = obtenerColumna(cols, 5);
                String fechaUltimaRaw = obtenerColumna(cols, 6);
                String costoRaw = obtenerColumna(cols, 7);
                String vacunadoRaw = obtenerColumna(cols, 8);
                String esterilizadoRaw = obtenerColumna(cols, 9);
                String urgenciaRaw = obtenerColumna(cols, 10);

                List<String> errores = new ArrayList<>();

                // 1. Validar y parsear id_caso
                Integer idCaso = null;
                if (idRaw.isEmpty()) {
                    errores.add("id_caso vacío");
                } else {
                    try {
                        idCaso = Integer.parseInt(idRaw);
                        if (idCaso <= 0) {
                            errores.add("id_caso debe ser mayor a 0");
                        } else if (idsVistos.contains(idCaso)) {
                            errores.add("id_caso duplicado en el archivo (" + idCaso + ")");
                        }
                    } catch (NumberFormatException e) {
                        errores.add("id_caso no es entero válido ('" + idRaw + "')");
                    }
                }

                // 2. Validar nombre
                if (nombreRaw.isEmpty()) {
                    errores.add("nombre vacío");
                }

                // 3. Normalizar y validar especie
                String especieNorm = normalizarEspecie(especieRaw);
                if (especieNorm == null) {
                    errores.add("especie fuera de catálogo ('" + especieRaw + "'; usar perro, gato u otro)");
                }

                // 4. Validar edad_meses (0 a 240)
                Integer edadMeses = null;
                if (edadRaw.isEmpty()) {
                    errores.add("edad_meses vacío");
                } else {
                    try {
                        edadMeses = Integer.parseInt(edadRaw);
                        if (edadMeses < 0 || edadMeses > 240) {
                            errores.add("edad_meses fuera de rango 0-240 (" + edadMeses + ")");
                        }
                    } catch (NumberFormatException e) {
                        errores.add("edad_meses no es entero válido ('" + edadRaw + "')");
                    }
                }

                // 5. Validar gravedad (1 a 5)
                Integer gravedad = null;
                if (gravedadRaw.isEmpty()) {
                    errores.add("gravedad vacía");
                } else {
                    try {
                        gravedad = Integer.parseInt(gravedadRaw);
                        if (gravedad < 1 || gravedad > 5) {
                            errores.add("gravedad fuera de rango 1-5 (" + gravedad + ")");
                        }
                    } catch (NumberFormatException e) {
                        errores.add("gravedad no es entero válido ('" + gravedadRaw + "')");
                    }
                }

                // 6. Validar fechas (AAAA-MM-DD, no futuras, fecha_ultima_atencion >= fecha_ingreso)
                LocalDate fechaIngreso = parsearFecha(fechaIngresoRaw, "fecha_ingreso", errores);
                LocalDate fechaUltima = parsearFecha(fechaUltimaRaw, "fecha_ultima_atencion", errores);

                if (fechaIngreso != null && fechaIngreso.isAfter(fechaCorte)) {
                    errores.add("fecha_ingreso es posterior a la fecha de corte (" + fechaCorte + ")");
                }
                if (fechaUltima != null && fechaUltima.isAfter(fechaCorte)) {
                    errores.add("fecha_ultima_atencion es posterior a la fecha de corte (" + fechaCorte + ")");
                }
                if (fechaIngreso != null && fechaUltima != null && fechaUltima.isBefore(fechaIngreso)) {
                    errores.add("fecha_ultima_atencion es anterior a fecha_ingreso");
                }

                // 7. Validar costo_estimado (> 0)
                Double costoEstimado = null;
                if (costoRaw.isEmpty()) {
                    errores.add("costo_estimado vacío");
                } else {
                    try {
                        costoEstimado = Double.parseDouble(costoRaw);
                        if (Double.isNaN(costoEstimado) || Double.isInfinite(costoEstimado) || costoEstimado <= 0.0) {
                            errores.add("costo_estimado debe ser mayor a 0 (" + costoRaw + ")");
                        }
                    } catch (NumberFormatException e) {
                        errores.add("costo_estimado no es numérico válido ('" + costoRaw + "')");
                    }
                }

                // 8. Normalizar booleanos
                Boolean vacunado = parsearBooleano(vacunadoRaw);
                if (vacunado == null) {
                    errores.add("vacunado inválido ('" + vacunadoRaw + "'; usar Sí/No)");
                }

                Boolean esterilizado = parsearBooleano(esterilizadoRaw);
                if (esterilizado == null) {
                    errores.add("esterilizado inválido ('" + esterilizadoRaw + "'; usar Sí/No)");
                }

                Boolean urgenciaVital = parsearBooleano(urgenciaRaw);
                if (urgenciaVital == null) {
                    errores.add("urgencia_vital inválida ('" + urgenciaRaw + "'; usar Sí/No)");
                }

                if (!errores.isEmpty()) {
                    anomalias.add(new AnomaliaETL(
                            numeroFila, idRaw, nombreRaw, String.join("; ", errores)
                    ));
                } else {
                    int diasSinAtencion = (int) ChronoUnit.DAYS.between(fechaUltima, fechaCorte);
                    if (diasSinAtencion < 0) {
                        diasSinAtencion = 0;
                    }

                    CasoAnimal caso = new CasoAnimal(
                            idCaso,
                            nombreRaw,
                            especieNorm,
                            edadMeses,
                            gravedad,
                            fechaIngreso,
                            fechaUltima,
                            diasSinAtencion,
                            costoEstimado,
                            vacunado,
                            esterilizado,
                            urgenciaVital,
                            false
                    );
                    idsVistos.add(idCaso);
                    validos.add(caso);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Error leyendo el archivo CSV: " + e.getMessage(), e);
        }

        int totalValidos = validos.size();
        int totalRechazados = anomalias.size();

        if (totalLeidos != totalValidos + totalRechazados) {
            throw new IllegalStateException(
                    "Invariante ETL violado: leídos (" + totalLeidos + ") != válidos (" + totalValidos + ") + rechazados (" + totalRechazados + ")"
            );
        }

        int idCarga = casoRepository.registrarCargaEtl(
                resultado.getNombreArchivo(), totalLeidos, totalValidos, totalRechazados
        );
        casoRepository.guardarCasosValidos(validos, reemplazarAnteriores);
        casoRepository.guardarAnomalias(idCarga, anomalias);

        resultado.setIdCarga(idCarga);
        resultado.setTotalLeidos(totalLeidos);
        resultado.setTotalValidos(totalValidos);
        resultado.setTotalRechazados(totalRechazados);
        resultado.setCasosValidos(validos);
        resultado.setAnomalias(anomalias);

        return resultado;
    }

    private void validarEncabezado(String lineaEncabezado) {
        String[] headers = lineaEncabezado.split(",", -1);
        String[] esperados = {
            "id_caso", "nombre", "especie", "edad_meses", "gravedad",
            "fecha_ingreso", "fecha_ultima_atencion", "costo_estimado",
            "vacunado", "esterilizado", "urgencia_vital"
        };

        if (headers.length != esperados.length) {
            throw new IllegalArgumentException(
                    "Encabezado CSV inválido: se esperaban " + esperados.length + " columnas y se encontraron " + headers.length
            );
        }

        for (int i = 0; i < esperados.length; i++) {
            if (!headers[i].trim().equalsIgnoreCase(esperados[i])) {
                throw new IllegalArgumentException(
                        "Columna inesperada en posición " + (i + 1) + ": '" + headers[i].trim() + "' (se esperaba '" + esperados[i] + "')"
                );
            }
        }
    }

    private String obtenerColumna(String[] cols, int index) {
        if (index < 0 || index >= cols.length) {
            return "";
        }
        return cols[index].trim();
    }

    private String normalizarEspecie(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String lower = raw.trim().toLowerCase();
        return switch (lower) {
            case "perro", "canino" -> "perro";
            case "gato", "felino" -> "gato";
            case "otro", "otra" -> "otro";
            default -> null;
        };
    }

    private LocalDate parsearFecha(String raw, String campo, List<String> errores) {
        if (raw == null || raw.isEmpty()) {
            errores.add(campo + " vacío");
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            errores.add(campo + " con formato inválido ('" + raw + "'; usar AAAA-MM-DD)");
            return null;
        }
    }

    private Boolean parsearBooleano(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String lower = raw.trim().toLowerCase();
        // Quitar acentos simples por si viene "sí" o "si"
        lower = lower.replace("í", "i");
        return switch (lower) {
            case "si", "s", "1", "true", "verdadero" -> true;
            case "no", "n", "0", "false", "falso" -> false;
            default -> null;
        };
    }
}