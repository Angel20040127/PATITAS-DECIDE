package com.patitas.ui;

import com.patitas.db.CasoRepository;
import com.patitas.decision.EscenarioService;
import com.patitas.decision.IndicadoresService;
import com.patitas.decision.PresupuestoSelector;
import com.patitas.decision.ResumenIndicadores;
import com.patitas.etl.EtlService;
import com.patitas.etl.ResultadoEtl;
import com.patitas.model.AnomaliaETL;
import com.patitas.model.CasoAnimal;
import com.patitas.model.ConfiguracionModelo;
import com.patitas.model.ResultadoEvaluacion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private static final String[] COLUMNAS_ANOMALIAS = {
        "fila_csv",
        "id_caso",
        "nombre",
        "especie",
        "edad_meses",
        "gravedad",
        "fecha_ingreso",
        "fecha_ultima_atencion",
        "costo_estimado",
        "vacunado",
        "esterilizado",
        "urgencia_vital",
        "motivo_rechazo",
        "columnas_invalidas"
    };

    private static final String[] COLUMNAS_RANKING = {
        "Posición",
        "ID",
        "Nombre",
        "Especie",
        "Gravedad",
        "Días sin atención",
        "Puntuación",
        "Costo ajustado",
        "Estado",
        "Explicación"
    };

    private final CasoRepository casoRepository;
    private final EtlService etlService;
    private final PresupuestoSelector presupuestoSelector = new PresupuestoSelector();
    private final IndicadoresService indicadoresService = new IndicadoresService();
    private final EscenarioService escenarioService = new EscenarioService();

    private final ConfiguracionModelo configuracion = new ConfiguracionModelo();

    // Pestaña 1: ETL
    private final DefaultTableModel modeloAnomalias;
    private final JTable tablaAnomalias;
    private final JCheckBox chkReemplazar;
    private final JLabel lblResumenCarga;

    // Pestaña 2: Tablero e Indicadores
    private final JLabel lblTotalPendientes = new JLabel("0");
    private final JLabel lblCriticosPendientes = new JLabel("0");
    private final JLabel lblCoberturaPresupuesto = new JLabel("0.0%");
    private final JLabel lblCasosCubiertos = new JLabel("0.0%");
    private final JLabel lblCostoMedio = new JLabel("$0.00");
    private final JLabel lblDiasPromedio = new JLabel("0.0 días");
    private final JLabel lblCostoCubierto = new JLabel("$0.00");
    private final JLabel lblPresupuestoRestante = new JLabel("$0.00");
    private final JLabel lblAlertaInsuficientes = new JLabel("");
    private final JPanel panelGraficas;

    // Pestaña 3: Ranking y Explicación
    private final DefaultTableModel modeloRanking;
    private final JTable tablaRanking;
    private final JTextArea txtDetalleExplicacion;

    // Pestaña 4: Escenarios y Parámetros
    private final JTextField txtPresupuestoSemanal = new JTextField("5000.0", 10);
    private final JTextField txtFactorCosto = new JTextField("1.0", 10);
    private final JTextField txtPesoGravedad = new JTextField("0.40", 10);
    private final JTextField txtPesoDias = new JTextField("0.25", 10);
    private final JTextField txtPesoVulnerabilidad = new JTextField("0.20", 10);
    private final JTextField txtPesoRiesgo = new JTextField("0.15", 10);
    private final JTextArea txtComparacionEscenarios = new JTextArea();

    // Cache de evaluación actual
    private List<CasoAnimal> casosActuales = new ArrayList<>();
    private List<ResultadoEvaluacion> evaluacionesActuales = new ArrayList<>();
    private ResumenIndicadores indicadoresActuales = new ResumenIndicadores();
    private String ultimoResumenEtl = "Sin carga realizada aún.";

    public MainFrame() {
        this.casoRepository = new CasoRepository();
        this.etlService = new EtlService(this.casoRepository);

        configurarValoresInicialesModelo();

        setTitle("Patitas Decide - Apoyo a Decisiones Veterinarias");
        setSize(1320, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Encabezado superior + botón Exportar reporte (.txt)
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(23, 58, 94));
        banner.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel lblTitulo = new JLabel("PATITAS DECIDE");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel lblSubtitulo = new JLabel("Sistema de apoyo a decisiones veterinarias y asignación presupuestal");
        lblSubtitulo.setForeground(new Color(203, 213, 225));
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel titulos = new JPanel(new BorderLayout());
        titulos.setOpaque(false);
        titulos.add(lblTitulo, BorderLayout.NORTH);
        titulos.add(lblSubtitulo, BorderLayout.SOUTH);

        JButton btnExportar = new JButton("Exportar reporte (.txt)");
        btnExportar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnExportar.setFocusPainted(false);
        btnExportar.addActionListener(e -> exportarReporteTxt());

        banner.add(titulos, BorderLayout.WEST);
        banner.add(btnExportar, BorderLayout.EAST);

        // Pestaña 1: ETL
        JPanel panelEtl = new JPanel(new BorderLayout(10, 10));
        panelEtl.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        JButton btnCargarCsv = new JButton("Cargar archivo CSV...") {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Color.BLACK);
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        btnCargarCsv.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCargarCsv.setForeground(Color.WHITE);
        btnCargarCsv.setOpaque(false);
        btnCargarCsv.setContentAreaFilled(false);
        btnCargarCsv.setBorderPainted(false);
        btnCargarCsv.setFocusPainted(false);

        chkReemplazar = new JCheckBox("Reemplazar casos anteriores en BD", true);
        lblResumenCarga = new JLabel(ultimoResumenEtl);
        lblResumenCarga.setFont(new Font("SansSerif", Font.BOLD, 12));

        barraAcciones.add(btnCargarCsv);
        barraAcciones.add(chkReemplazar);
        barraAcciones.add(lblResumenCarga);

        modeloAnomalias = new DefaultTableModel(COLUMNAS_ANOMALIAS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAnomalias = new JTable(modeloAnomalias);
        tablaAnomalias.setRowHeight(24);
        tablaAnomalias.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        configurarAnchosAnomalias();

        int idxColsInvalidas = modeloAnomalias.findColumn("columnas_invalidas");
        tablaAnomalias.setDefaultRenderer(Object.class, new ColumnaInvalidaRenderer(idxColsInvalidas));

        JScrollPane scrollAnomalias = new JScrollPane(tablaAnomalias);
        scrollAnomalias.setBorder(BorderFactory.createTitledBorder("Anomalías detectadas durante la carga ETL"));

        panelEtl.add(barraAcciones, BorderLayout.NORTH);
        panelEtl.add(scrollAnomalias, BorderLayout.CENTER);

        // Pestaña 2: Tablero e Indicadores
        panelGraficas = crearPanelGraficas();
        JPanel panelIndicadores = crearPanelIndicadores();

        // Pestaña 3: Ranking y Explicación
        modeloRanking = new DefaultTableModel(COLUMNAS_RANKING, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaRanking = new JTable(modeloRanking);
        tablaRanking.setRowHeight(24);
        tablaRanking.setDefaultRenderer(Object.class, crearRendererEstadoRanking());
        txtDetalleExplicacion = new JTextArea(5, 80);
        txtDetalleExplicacion.setEditable(false);
        txtDetalleExplicacion.setLineWrap(true);
        txtDetalleExplicacion.setWrapStyleWord(true);
        JPanel panelRanking = crearPanelRanking();

        // Pestaña 4: Escenarios y Parámetros
        txtComparacionEscenarios.setEditable(false);
        txtComparacionEscenarios.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JPanel panelEscenarios = crearPanelEscenarios();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Carga de Datos (ETL)", panelEtl);
        tabs.addTab("2. Tablero e Indicadores", panelIndicadores);
        tabs.addTab("3. Ranking y Explicación", panelRanking);
        tabs.addTab("4. Escenarios y Parámetros", panelEscenarios);

        add(banner, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        btnCargarCsv.addActionListener(e -> seleccionarYProcesarCsv());

        // Carga inicial desde BD si ya existen casos
        refrescarDecisionesDesdeBd();
    }

    private void configurarValoresInicialesModelo() {
        configuracion.setPresupuestoSemanal(5000.0);
        configuracion.setFactorCosto(1.0);
        configuracion.setPesoGravedad(0.40);
        configuracion.setPesoDiasSinAtencion(0.25);
        configuracion.setPesoVulnerabilidad(0.20);
        configuracion.setPesoRiesgoSanitario(0.15);
    }

    private JPanel crearPanelIndicadores() {
        JPanel contenedor = new JPanel(new BorderLayout(12, 12));
        contenedor.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel superior = new JPanel(new BorderLayout(10, 10));
        JPanel grid = new JPanel(new GridLayout(2, 4, 12, 12));
        grid.add(crearTarjetaIndicador("Casos Pendientes", lblTotalPendientes));
        grid.add(crearTarjetaIndicador("Críticos (Gravedad ≥ 4)", lblCriticosPendientes));
        grid.add(crearTarjetaIndicador("Cobertura Presupuesto", lblCoberturaPresupuesto));
        grid.add(crearTarjetaIndicador("Casos Cubiertos", lblCasosCubiertos));
        grid.add(crearTarjetaIndicador("Costo Medio / Caso", lblCostoMedio));
        grid.add(crearTarjetaIndicador("Días Prom. Sin Atención", lblDiasPromedio));
        grid.add(crearTarjetaIndicador("Costo Total Cubierto", lblCostoCubierto));
        grid.add(crearTarjetaIndicador("Presupuesto Restante", lblPresupuestoRestante));

        superior.add(grid, BorderLayout.CENTER);
        superior.setPreferredSize(new Dimension(0, 230));

        panelGraficas.setBorder(BorderFactory.createTitledBorder("Gráficas de Cobertura y Casos"));

        JPanel pie = new JPanel(new BorderLayout());
        lblAlertaInsuficientes.setForeground(new Color(180, 83, 9));
        lblAlertaInsuficientes.setFont(new Font("SansSerif", Font.BOLD, 12));

        JButton btnRefrescar = new JButton("Actualizar indicadores");
        btnRefrescar.addActionListener(e -> refrescarDecisionesDesdeBd());

        pie.add(lblAlertaInsuficientes, BorderLayout.WEST);
        pie.add(btnRefrescar, BorderLayout.EAST);

        contenedor.add(superior, BorderLayout.NORTH);
        contenedor.add(panelGraficas, BorderLayout.CENTER);
        contenedor.add(pie, BorderLayout.SOUTH);
        return contenedor;
    }

    private JPanel crearPanelGraficas() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, w, h);

                double coberturaPct = Math.min(100.0, Math.max(0.0, indicadoresActuales.getCoberturaPresupuestoPct()));
                double cubiertosPct = Math.min(100.0, Math.max(0.0, indicadoresActuales.getCasosCubiertosPct()));

                int margenX = 24;
                int anchoBarraMax = Math.max(140, w - (margenX * 2) - 210);
                int altoBarra = 24;

                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(new Color(15, 23, 42));
                g2.drawString("Cobertura de presupuesto semanal", margenX, 38);

                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(margenX, 48, anchoBarraMax, altoBarra, 8, 8);

                g2.setColor(new Color(29, 78, 216));
                g2.fillRoundRect(margenX, 48, (int) (anchoBarraMax * (coberturaPct / 100.0)), altoBarra, 8, 8);

                g2.drawString(
                        String.format(Locale.US, "%.1f%% ($%.2f)", coberturaPct, indicadoresActuales.getCostoTotalCubierto()),
                        margenX + anchoBarraMax + 14,
                        65
                );

                g2.setColor(new Color(15, 23, 42));
                g2.drawString("Porcentaje de casos cubiertos", margenX, 104);

                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(margenX, 114, anchoBarraMax, altoBarra, 8, 8);

                g2.setColor(new Color(22, 163, 74));
                g2.fillRoundRect(margenX, 114, (int) (anchoBarraMax * (cubiertosPct / 100.0)), altoBarra, 8, 8);

                g2.drawString(
                        String.format(Locale.US, "%.1f%% (%d pendientes)", cubiertosPct, indicadoresActuales.getTotalPendientes()),
                        margenX + anchoBarraMax + 14,
                        131
                );

                g2.dispose();
            }
        };
    }

    private JPanel crearTarjetaIndicador(String titulo, JLabel valorLabel) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTit.setForeground(new Color(100, 116, 139));

        valorLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        valorLabel.setForeground(new Color(15, 23, 42));

        card.add(lblTit, BorderLayout.NORTH);
        card.add(valorLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel crearPanelRanking() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        tablaRanking.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tablaRanking.getSelectedRow();
                if (fila >= 0 && fila < evaluacionesActuales.size()) {
                    txtDetalleExplicacion.setText(evaluacionesActuales.get(fila).getExplicacion());
                }
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaRanking);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Priorización y Asignación Presupuestal"));

        JScrollPane scrollExplicacion = new JScrollPane(txtDetalleExplicacion);
        scrollExplicacion.setBorder(BorderFactory.createTitledBorder("Explicación detallada del cálculo"));

        panel.add(scrollTabla, BorderLayout.CENTER);
        panel.add(scrollExplicacion, BorderLayout.SOUTH);
        return panel;
    }

    private DefaultTableCellRenderer crearRendererEstadoRanking() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estado = row >= 0 && row < evaluacionesActuales.size()
                        ? evaluacionesActuales.get(row).getEstadoDecision()
                        : "";

                if ("EMERGENCIA".equals(estado)) {
                    c.setBackground(new Color(254, 202, 202));
                    c.setForeground(new Color(153, 27, 27));
                } else if ("CUBIERTO".equals(estado)) {
                    c.setBackground(new Color(220, 252, 231));
                    c.setForeground(new Color(22, 101, 52));
                } else if ("PRIORIDAD_ALTA_SIN_COBERTURA".equals(estado)) {
                    c.setBackground(new Color(254, 243, 199));
                    c.setForeground(new Color(146, 64, 14));
                } else {
                    c.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                    c.setForeground(isSelected ? table.getSelectionForeground() : new Color(31, 41, 55));
                }
                return c;
            }
        };
    }

    private JPanel crearPanelEscenarios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        form.add(new JLabel("Presupuesto semanal ($):"));
        form.add(txtPresupuestoSemanal);
        form.add(new JLabel("Factor costo:"));
        form.add(txtFactorCosto);
        form.add(new JLabel("Peso gravedad:"));
        form.add(txtPesoGravedad);
        form.add(new JLabel("Peso días:"));
        form.add(txtPesoDias);
        form.add(new JLabel("Peso vuln.:"));
        form.add(txtPesoVulnerabilidad);
        form.add(new JLabel("Peso riesgo:"));
        form.add(txtPesoRiesgo);

        JButton btnAplicarYComparar = new JButton("Aplicar y comparar escenarios");
        btnAplicarYComparar.addActionListener(e -> aplicarParametrosYComparar());
        form.add(btnAplicarYComparar);

        JScrollPane scrollEsc = new JScrollPane(txtComparacionEscenarios);
        scrollEsc.setBorder(BorderFactory.createTitledBorder("Comparativa de Escenarios"));

        panel.add(form, BorderLayout.NORTH);
        panel.add(scrollEsc, BorderLayout.CENTER);
        return panel;
    }

    private void configurarAnchosAnomalias() {
        int[] anchos = {70, 75, 130, 90, 95, 85, 115, 145, 115, 85, 95, 105, 360, 180};
        for (int i = 0; i < anchos.length && i < tablaAnomalias.getColumnCount(); i++) {
            tablaAnomalias.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    private void seleccionarYProcesarCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        int opcion = chooser.showOpenDialog(this);
        if (opcion != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = chooser.getSelectedFile();
        try {
            ResultadoEtl resultado = etlService.procesarCsv(archivo, chkReemplazar.isSelected());
            ultimoResumenEtl = String.format(
                    "Carga #%d (%s) -> Leídos: %d | Válidos: %d | Rechazados: %d",
                    resultado.getIdCarga(),
                    resultado.getNombreArchivo(),
                    resultado.getTotalLeidos(),
                    resultado.getTotalValidos(),
                    resultado.getTotalRechazados()
            );
            lblResumenCarga.setText(ultimoResumenEtl);
            cargarTablaAnomalias(resultado);
            refrescarDecisionesDesdeBd();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al procesar el CSV: " + ex.getMessage(),
                    "Error ETL",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cargarTablaAnomalias(ResultadoEtl resultado) {
        modeloAnomalias.setRowCount(0);
        if (resultado == null || resultado.getAnomalias() == null) {
            return;
        }

        for (AnomaliaETL a : resultado.getAnomalias()) {
            modeloAnomalias.addRow(new Object[]{
                a.getFilaCsv(),
                a.getIdCasoRaw(),
                a.getNombreRaw(),
                a.getEspecieRaw(),
                a.getEdadMesesRaw(),
                a.getGravedadRaw(),
                a.getFechaIngresoRaw(),
                a.getFechaUltimaAtencionRaw(),
                a.getCostoEstimadoRaw(),
                a.getVacunadoRaw(),
                a.getEsterilizadoRaw(),
                a.getUrgenciaVitalRaw(),
                a.getMotivoRechazo(),
                a.getColumnasInvalidas()
            });
        }
    }

    private void aplicarParametrosYComparar() {
        try {
            configuracion.setPresupuestoSemanal(Double.parseDouble(txtPresupuestoSemanal.getText().trim()));
            configuracion.setFactorCosto(Double.parseDouble(txtFactorCosto.getText().trim()));
            configuracion.setPesoGravedad(Double.parseDouble(txtPesoGravedad.getText().trim()));
            configuracion.setPesoDiasSinAtencion(Double.parseDouble(txtPesoDias.getText().trim()));
            configuracion.setPesoVulnerabilidad(Double.parseDouble(txtPesoVulnerabilidad.getText().trim()));
            configuracion.setPesoRiesgoSanitario(Double.parseDouble(txtPesoRiesgo.getText().trim()));

            refrescarDecisionesDesdeBd();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Verifica que todos los parámetros numéricos tengan formato válido.",
                    "Parámetros inválidos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void refrescarDecisionesDesdeBd() {
        try {
            casosActuales = casoRepository.obtenerCasosPendientes();
            evaluacionesActuales = presupuestoSelector.evaluarCasos(casosActuales, configuracion);
            indicadoresActuales = indicadoresService.calcular(evaluacionesActuales, configuracion);

            actualizarIndicadoresUi();
            actualizarRankingUi();
            txtComparacionEscenarios.setText(escenarioService.compararEscenarios(
                    casosActuales, configuracion, configuracion.getPresupuestoSemanal()
            ));
        } catch (Exception ex) {
            txtComparacionEscenarios.setText("No se pudieron cargar casos pendientes: " + ex.getMessage());
        }
    }

    private void actualizarIndicadoresUi() {
        lblTotalPendientes.setText(String.valueOf(indicadoresActuales.getTotalPendientes()));
        lblCriticosPendientes.setText(String.valueOf(indicadoresActuales.getCasosCriticosPendientes()));
        lblCoberturaPresupuesto.setText(String.format(Locale.US, "%.1f%%", indicadoresActuales.getCoberturaPresupuestoPct()));
        lblCasosCubiertos.setText(String.format(Locale.US, "%.1f%%", indicadoresActuales.getCasosCubiertosPct()));
        lblCostoMedio.setText(String.format(Locale.US, "$%.2f", indicadoresActuales.getCostoMedioPorCaso()));
        lblDiasPromedio.setText(String.format(Locale.US, "%.1f días", indicadoresActuales.getDiasPromedioSinAtencion()));
        lblCostoCubierto.setText(String.format(Locale.US, "$%.2f", indicadoresActuales.getCostoTotalCubierto()));
        lblPresupuestoRestante.setText(String.format(Locale.US, "$%.2f", indicadoresActuales.getPresupuestoRestante()));

        lblAlertaInsuficientes.setText(
                indicadoresActuales.isDatosInsuficientes()
                        ? "Aviso: hay menos de 3 casos pendientes; los indicadores estadísticos pueden ser limitados."
                        : ""
        );
        panelGraficas.repaint();
    }

    private void actualizarRankingUi() {
        modeloRanking.setRowCount(0);
        int pos = 1;
        for (ResultadoEvaluacion ev : evaluacionesActuales) {
            CasoAnimal c = ev.getCaso();
            modeloRanking.addRow(new Object[]{
                "EMERGENCIA".equals(ev.getEstadoDecision()) ? "URG" : pos++,
                c.getIdCaso(),
                c.getNombre(),
                c.getEspecie(),
                c.getGravedad(),
                c.getDiasSinAtencion(),
                String.format(Locale.US, "%.1f", ev.getPuntuacion()),
                String.format(Locale.US, "$%.2f", ev.getCostoAjustado()),
                ev.getEstadoDecision(),
                ev.getExplicacion()
            });
        }
        txtDetalleExplicacion.setText(
                evaluacionesActuales.isEmpty() ? "" : evaluacionesActuales.get(0).getExplicacion()
        );
    }

    private void exportarReporteTxt() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("reporte_patitas_decide.txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File destino = chooser.getSelectedFile();
        if (!destino.getName().toLowerCase(Locale.ROOT).endsWith(".txt")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".txt");
        }

        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            pw.println("PATITAS DECIDE - REPORTE DE DECISIÓN VETERINARIA");
            pw.println("Generado: " + LocalDateTime.now());
            pw.println("Última carga ETL: " + ultimoResumenEtl);
            pw.println("------------------------------------------------------------");
            pw.printf(Locale.US, "Pendientes: %d | Críticos: %d | Cobertura: %.1f%% | Cubiertos: %.1f%%%n",
                    indicadoresActuales.getTotalPendientes(),
                    indicadoresActuales.getCasosCriticosPendientes(),
                    indicadoresActuales.getCoberturaPresupuestoPct(),
                    indicadoresActuales.getCasosCubiertosPct());
            pw.printf(Locale.US, "Costo cubierto: $%.2f | Restante: $%.2f | Costo medio: $%.2f | Días prom: %.1f%n%n",
                    indicadoresActuales.getCostoTotalCubierto(),
                    indicadoresActuales.getPresupuestoRestante(),
                    indicadoresActuales.getCostoMedioPorCaso(),
                    indicadoresActuales.getDiasPromedioSinAtencion());

            pw.println("=== RANKING Y ASIGNACIÓN ===");
            for (ResultadoEvaluacion ev : evaluacionesActuales) {
                pw.println(ev.getExplicacion());
            }

            pw.println("\n=== ESCENARIOS ===");
            pw.println(txtComparacionEscenarios.getText());

            JOptionPane.showMessageDialog(this, "Reporte exportado en:\n" + destino.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al exportar reporte: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}