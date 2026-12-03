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
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class EtlService {
    private static final int COLUMNAS_ESPERADAS = 11;
    private static final int EDAD_MIN_MESES = 0;
    private static final int EDAD_MAX_MESES = 240; // Máximo 20 años
    private static final int GRAVEDAD_MIN = 1;
    private static final int GRAVEDAD_MAX = 5;
    private static final double COSTO_MIN = 0.0;
    private static final double COSTO_MAX = 500_000.0;

    private static final Set<String> ESPECIES_VALIDAS = Set.of("perro", "gato", "otro");
    private static final Pattern PATRON_NOMBRE_VALIDO =
            Pattern.compile("^[\\p{L}áéíóúÁÉÍÓÚñÑ]+(?:[ '\\-.][\\p{L}áéíóúÁÉÍÓÚñÑ]+)*$");
    private static final Pattern PATRON_CAMEL_CASE_PEGADO =
            Pattern.compile(".*[a-zñáéíóú][A-ZÑÁÉÍÓÚ].*");
    private static final List<String> PALABRAS_NO_NOMBRE = List.of(
            "duplicado", "sincosto", "sin_costo", "sin costo",
            "gravedad", "fechamala", "fecha_mala", "fecha mala",
            "prueba", "test", "ejemplo", "error", "n/a", "null", "sin nombre"
    );
    private static final List<DateTimeFormatter> FORMATOS_FECHA = List.of(
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ISO_LOCAL_DATE // yyyy-MM-dd
    );

    private final CasoRepository casoRepository;

    public EtlService(CasoRepository casoRepository) {
        this.casoRepository = casoRepository;
    }

    public ResultadoEtl procesarCsv(File archivo, boolean reemplazarAnteriores) throws IOException {
        if (archivo == null || !archivo.exists() || !archivo.isFile()) {
            throw new IOException("El archivo CSV seleccionado no existe o no es válido.");
        }

        int totalLeidos = 0;
        int totalValidos = 0;
        int totalRechazados = 0;

        List<CasoAnimal> casosValidos = new ArrayList<>();
        List<AnomaliaETL> anomalias = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {

            String linea;
            int numeroFila = 0;
            boolean primeraLinea = true;

            while ((linea = br.readLine()) != null) {
                numeroFila++;

                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] columnas = linea.split(",", -1);

                if (primeraLinea) {
                    primeraLinea = false;
                    if (columnas.length != COLUMNAS_ESPERADAS) {
                        throw new IllegalArgumentException(
                                "Encabezado CSV inválido: se esperaban " + COLUMNAS_ESPERADAS
                                        + " columnas y se encontraron " + columnas.length
                        );
                    }
                    if (esEncabezado(columnas)) {
                        continue;
                    }
                }

                totalLeidos++;

                ValidacionFilaResultado validacion = validarFilaCompleta(columnas);
                if (validacion.esValida()) {
                    casosValidos.add(validacion.getCaso());
                    totalValidos++;
                } else {
                    totalRechazados++;
                    anomalias.add(new AnomaliaETL(
                            numeroFila,
                            valorSeguro(columnas, 0),
                            valorSeguro(columnas, 1),
                            valorSeguro(columnas, 2),
                            valorSeguro(columnas, 3),
                            valorSeguro(columnas, 4),
                            valorSeguro(columnas, 5),
                            valorSeguro(columnas, 6),
                            valorSeguro(columnas, 7),
                            valorSeguro(columnas, 8),
                            valorSeguro(columnas, 9),
                            valorSeguro(columnas, 10),
                            validacion.getMotivoConsolidado(),
                            validacion.getColumnasInvalidasTexto()
                    ));
                }
            }
        }

        int idCarga = casoRepository.registrarCargaEtl(
                archivo.getName(), totalLeidos, totalValidos, totalRechazados
        );
        casoRepository.guardarCasosValidos(casosValidos, reemplazarAnteriores);
        if (!anomalias.isEmpty()) {
            casoRepository.guardarAnomalias(idCarga, anomalias);
        }

        ResultadoEtl resultado = new ResultadoEtl(
                idCarga,
                archivo.getName(),
                totalLeidos,
                totalValidos,
                totalRechazados,
                anomalias
        );
        resultado.setCasosValidos(casosValidos);
        return resultado;
    }

    private String valorSeguro(String[] cols, int idx) {
        return (cols != null && idx >= 0 && idx < cols.length) ? cols[idx].trim() : "";
    }

    private boolean esEncabezado(String[] columnas) {
        String col0 = columnas[0].trim().toLowerCase(Locale.ROOT);
        String col1 = columnas[1].trim().toLowerCase(Locale.ROOT);
        return col0.contains("id_caso") || col1.contains("nombre");
    }

    private boolean esNombreValido(String nombre) {
        if (nombre == null) {
            return false;
        }
        String limpio = nombre.trim().replaceAll("\\s+", " ");
        if (limpio.length() < 2 || limpio.length() > 60) {
            return false;
        }
        if (PATRON_CAMEL_CASE_PEGADO.matcher(limpio).matches()) {
            return false;
        }
        String minusculas = limpio.toLowerCase(Locale.ROOT);
        for (String palabra : PALABRAS_NO_NOMBRE) {
            if (minusculas.contains(palabra)) {
                return false;
            }
        }
        if (limpio.matches("(.)\\1{2,}")) {
            return false;
        }
        return PATRON_NOMBRE_VALIDO.matcher(limpio).matches();
    }

    private ValidacionFilaResultado validarFilaCompleta(String[] cols) {
        List<String> motivos = new ArrayList<>();
        Set<String> colsMal = new LinkedHashSet<>();

        if (cols.length != COLUMNAS_ESPERADAS) {
            motivos.add("Se esperaban " + COLUMNAS_ESPERADAS + " columnas y se encontraron " + cols.length);
            return ValidacionFilaResultado.invalida(motivos, colsMal);
        }

        String idRaw = cols[0].trim();
        String nombreRaw = cols[1].trim();
        String especieRaw = cols[2].trim().toLowerCase(Locale.ROOT);
        String edadRaw = cols[3].trim();
        String gravedadRaw = cols[4].trim();
        String fechaIngresoRaw = cols[5].trim();
        String fechaUltimaRaw = cols[6].trim();
        String costoRaw = cols[7].trim();
        String vacunadoRaw = cols[8].trim();
        String esterilizadoRaw = cols[9].trim();
        String urgenciaRaw = cols[10].trim();

        // 1. id_caso
        Integer idCaso = null;
        try {
            int parsedId = Integer.parseInt(idRaw);
            if (parsedId <= 0) {
                motivos.add("id_caso debe ser mayor a 0 (" + parsedId + ")");
                colsMal.add("id_caso");
            } else {
                idCaso = parsedId;
            }
        } catch (NumberFormatException e) {
            motivos.add("id_caso inválido (" + idRaw + ")");
            colsMal.add("id_caso");
        }

        // 2. nombre
        if (!esNombreValido(nombreRaw)) {
            motivos.add("nombre inválido (" + nombreRaw + ")");
            colsMal.add("nombre");
        }

        // 3. especie (perro, gato, otro)
        if (!ESPECIES_VALIDAS.contains(especieRaw)) {
            motivos.add("especie inválida (" + especieRaw + "; solo perro, gato u otro)");
            colsMal.add("especie");
        }

        // 4. edad_meses (0..240)
        Integer edadMeses = null;
        try {
            int parsedEdad = Integer.parseInt(edadRaw);
            if (parsedEdad < EDAD_MIN_MESES || parsedEdad > EDAD_MAX_MESES) {
                motivos.add("edad_meses fuera de rango 0-240 (" + parsedEdad + ")");
                colsMal.add("edad_meses");
            } else {
                edadMeses = parsedEdad;
            }
        } catch (NumberFormatException e) {
            motivos.add("edad_meses no numérica (" + edadRaw + ")");
            colsMal.add("edad_meses");
        }

        // 5. gravedad (1..5)
        Integer gravedad = null;
        try {
            int parsedGrav = Integer.parseInt(gravedadRaw);
            if (parsedGrav < GRAVEDAD_MIN || parsedGrav > GRAVEDAD_MAX) {
                motivos.add("gravedad fuera de rango 1-5 (" + parsedGrav + ")");
                colsMal.add("gravedad");
            } else {
                gravedad = parsedGrav;
            }
        } catch (NumberFormatException e) {
            motivos.add("gravedad no numérica (" + gravedadRaw + ")");
            colsMal.add("gravedad");
        }

        // 6 y 7. fechas (dd/MM/yyyy o yyyy-MM-dd, no futuras y ultima >= ingreso)
        LocalDate fechaIngreso = validarFecha(fechaIngresoRaw, "fecha_ingreso", motivos, colsMal);
        LocalDate fechaUltima = validarFecha(fechaUltimaRaw, "fecha_ultima_atencion", motivos, colsMal);
        if (fechaIngreso != null && fechaUltima != null && fechaUltima.isBefore(fechaIngreso)) {
            motivos.add("fecha_ultima_atencion es anterior a fecha_ingreso");
            colsMal.add("fecha_ingreso");
            colsMal.add("fecha_ultima_atencion");
        }

        // 8. costo_estimado (> 0 y <= 500000)
        Double costoEstimado = null;
        try {
            double parsedCosto = Double.parseDouble(costoRaw);
            if (Double.isNaN(parsedCosto) || Double.isInfinite(parsedCosto)) {
                motivos.add("costo_estimado inválido (" + costoRaw + ")");
                colsMal.add("costo_estimado");
            } else if (parsedCosto <= COSTO_MIN) {
                motivos.add("costo_estimado debe ser mayor a 0 (" + parsedCosto + ")");
                colsMal.add("costo_estimado");
            } else if (parsedCosto > COSTO_MAX) {
                motivos.add(String.format(
                        Locale.US, "costo_estimado excede el límite de %.2f (%.2f)", COSTO_MAX, parsedCosto
                ));
                colsMal.add("costo_estimado");
            } else {
                costoEstimado = parsedCosto;
            }
        } catch (NumberFormatException e) {
            motivos.add("costo_estimado no numérico (" + costoRaw + ")");
            colsMal.add("costo_estimado");
        }

        // 9, 10 y 11. vacunado, esterilizado y urgencia_vital (solo Si / No)
        Boolean vacunado = validarSiNo(vacunadoRaw, "vacunado", motivos, colsMal);
        Boolean esterilizado = validarSiNo(esterilizadoRaw, "esterilizado", motivos, colsMal);
        Boolean urgenciaVital = validarSiNo(urgenciaRaw, "urgencia_vital", motivos, colsMal);

        if (!motivos.isEmpty()) {
            return ValidacionFilaResultado.invalida(motivos, colsMal);
        }

        int diasSinAtencion = (int) Math.max(0, ChronoUnit.DAYS.between(fechaUltima, LocalDate.now()));

        CasoAnimal caso = new CasoAnimal(
                idCaso,
                nombreRaw,
                especieRaw,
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
        return ValidacionFilaResultado.valida(caso);
    }

    private LocalDate validarFecha(
            String valor, String nombreCampo, List<String> motivos, Set<String> colsMal) {
        if (valor.isEmpty()) {
            motivos.add(nombreCampo + " vacía");
            colsMal.add(nombreCampo);
            return null;
        }
        LocalDate fecha = parsearDosFormatos(valor);
        if (fecha == null) {
            motivos.add(nombreCampo + " con formato inválido, use dd/MM/yyyy o yyyy-MM-dd (" + valor + ")");
            colsMal.add(nombreCampo);
            return null;
        }
        if (fecha.isAfter(LocalDate.now())) {
            motivos.add(nombreCampo + " no puede ser una fecha futura (" + valor + ")");
            colsMal.add(nombreCampo);
            return null;
        }
        return fecha;
    }

    private LocalDate parsearDosFormatos(String texto) {
        for (DateTimeFormatter fmt : FORMATOS_FECHA) {
            try {
                return LocalDate.parse(texto, fmt);
            } catch (DateTimeParseException ignored) {
                // Intenta con el siguiente formato
            }
        }
        return null;
    }

    private Boolean validarSiNo(
            String valor, String nombreCampo, List<String> motivos, Set<String> colsMal) {
        String norm = valor.toLowerCase(Locale.ROOT);
        if ("si".equals(norm) || "sí".equals(norm)) {
            return Boolean.TRUE;
        }
        if ("no".equals(norm)) {
            return Boolean.FALSE;
        }
        motivos.add(nombreCampo + " inválido (" + valor + "; solo se permite Si o No)");
        colsMal.add(nombreCampo);
        return null;
    }

    private static final class ValidacionFilaResultado {
        private final CasoAnimal caso;
        private final List<String> motivos;
        private final Set<String> columnasInvalidas;

        private ValidacionFilaResultado(CasoAnimal caso, List<String> motivos, Set<String> columnasInvalidas) {
            this.caso = caso;
            this.motivos = motivos;
            this.columnasInvalidas = columnasInvalidas;
        }

        static ValidacionFilaResultado valida(CasoAnimal caso) {
            return new ValidacionFilaResultado(caso, List.of(), Set.of());
        }

        static ValidacionFilaResultado invalida(List<String> motivos, Set<String> columnasInvalidas) {
            return new ValidacionFilaResultado(null, motivos, columnasInvalidas);
        }

        boolean esValida() {
            return caso != null && motivos.isEmpty();
        }

        CasoAnimal getCaso() {
            return caso;
        }

        String getMotivoConsolidado() {
            return String.join(" | ", motivos);
        }

        String getColumnasInvalidasTexto() {
            return String.join(", ", columnasInvalidas);
        }
    }
}