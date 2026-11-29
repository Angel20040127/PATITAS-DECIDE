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
import java.awt.GridLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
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
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

public class MainFrame extends JFrame {
    private static final Color FONDO_APP = new Color(0xF4, 0xF6, 0xF9);
    private static final Color BLANCO_TARJETA = Color.WHITE;
    private static final Color AZUL_PRIMARIO = new Color(0x1E, 0x3A, 0x5F);
    private static final Color AZUL_ACENTO = new Color(0x25, 0x63, 0xEB);
    private static final Color TEXTO_OSCURO = new Color(0x1F, 0x29, 0x37);
    private static final Color TEXTO_SECUNDARIO = new Color(0x6B, 0x72, 0x80);
    private static final Color BORDE_SUAVE = new Color(0xD1, 0xD5, 0xDB);

    private static final Color EMERGENCIA_BG = new Color(0xFE, 0xE2, 0xE2);
    private static final Color EMERGENCIA_FG = new Color(0x99, 0x1B, 0x1B);
    private static final Color CUBIERTO_BG = new Color(0xDC, 0xFC, 0xE7);
    private static final Color CUBIERTO_FG = new Color(0x16, 0x65, 0x34);
    private static final Color ALERTA_BG = new Color(0xFE, 0xF3, 0xC7);
    private static final Color ALERTA_FG = new Color(0x92, 0x40, 0x0E);

    private static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FUENTE_SECCION = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FUENTE_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FUENTE_METRICA = new Font("Segoe UI", Font.BOLD, 18);

    private final CasoRepository casoRepository = new CasoRepository();
    private final EtlService etlService = new EtlService(casoRepository);
    private final PresupuestoSelector presupuestoSelector = new PresupuestoSelector();
    private final IndicadoresService indicadoresService = new IndicadoresService();
    private final EscenarioService escenarioService = new EscenarioService();
    private final ConfiguracionModelo config = new ConfiguracionModelo();

    private List<CasoAnimal> casosActuales = new ArrayList<>();
    private List<ResultadoEvaluacion> evaluacionesActuales = new ArrayList<>();

    // Componentes Carga ETL
    private JLabel lblResumenEtl;
    private DefaultTableModel modeloAnomalias;
    private JTable tablaAnomalias;

    // Componentes Tablero
    private JLabel lblCriticos;
    private JLabel lblCoberturaPresupuesto;
    private JLabel lblCasosCubiertos;
    private JLabel lblCostoMedio;
    private JLabel lblDiasPromedio;
    private JPanel panelAlertaTablero;
    private JLabel lblAlertaTablero;
    private DefaultCategoryDataset datasetGrafica;

    // Componentes Ranking y Explicación
    private JComboBox<String> cmbEspecie;
    private JComboBox<String> cmbGravedadMin;
    private DefaultTableModel modeloRanking;
    private JTable tablaRanking;
    private JTextArea txtExplicacion;

    // Componentes Escenarios
    private JTextField txtPresupuesto;
    private JTextField txtFactorCosto;
    private JTextField txtPesoGravedad;
    private JTextField txtPesoDias;
    private JTextField txtPesoVuln;
    private JTextField txtPesoRiesgo;
    private JTextArea txtComparacionEscenarios;

    public MainFrame() {
        setTitle("Patitas Decide - Apoyo a Decisiones Veterinarias");
        setSize(1160, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponentes();
        cargarDatosDesdeBd();
    }

    private Border bordeTarjeta() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );
    }

    private void estilizarTarjeta(JPanel panel) {
        panel.setBackground(BLANCO_TARJETA);
        panel.setBorder(bordeTarjeta());
    }

    private void estilizarBotonPrimario(JButton boton) {
        boton.setContentAreaFilled(false);
        boton.setOpaque(true);
        boton.setBackground(AZUL_ACENTO);
        boton.setForeground(Color.WHITE);
        boton.setFont(FUENTE_BOLD);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AZUL_PRIMARIO, 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
    }

    private void estilizarBotonSecundario(JButton boton) {
        boton.setContentAreaFilled(false);
        boton.setOpaque(true);
        boton.setBackground(BLANCO_TARJETA);
        boton.setForeground(TEXTO_OSCURO);
        boton.setFont(FUENTE_BOLD);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1, true),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
    }

    private void estilizarTabla(JTable tabla, int columnaEstado) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(26);
        tabla.setGridColor(new Color(0xE5, 0xE7, 0xEB));
        tabla.setShowVerticalLines(false);
        tabla.setSelectionBackground(new Color(0xDB, 0xEA, 0xFE));
        tabla.setSelectionForeground(TEXTO_OSCURO);

        JTableHeader header = tabla.getTableHeader();
        if (header != null) {
            header.setFont(FUENTE_BOLD);
            header.setBackground(new Color(0xE5, 0xE7, 0xEB));
            header.setForeground(TEXTO_OSCURO);
        }

        if (columnaEstado >= 0 && columnaEstado < tabla.getColumnCount()) {
            tabla.getColumnModel().getColumn(columnaEstado).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                                                               boolean isSelected, boolean hasFocus,
                                                               int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    setFont(FUENTE_BOLD);
                    setHorizontalAlignment(SwingConstants.CENTER);
                    if (isSelected) {
                        return c;
                    }
                    String estado = value != null ? value.toString() : "";
                    switch (estado) {
                        case "EMERGENCIA" -> {
                            c.setBackground(EMERGENCIA_BG);
                            c.setForeground(EMERGENCIA_FG);
                        }
                        case "CUBIERTO" -> {
                            c.setBackground(CUBIERTO_BG);
                            c.setForeground(CUBIERTO_FG);
                        }
                        case "PRIORIDAD_ALTA_SIN_COBERTURA" -> {
                            c.setBackground(ALERTA_BG);
                            c.setForeground(ALERTA_FG);
                        }
                        default -> {
                            c.setBackground(row % 2 == 0 ? BLANCO_TARJETA : new Color(0xF9, 0xFA, 0xFB));
                            c.setForeground(TEXTO_OSCURO);
                        }
                    }
                    return c;
                }
            });
        }
    }

    private void initComponentes() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(FONDO_APP);
        root.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        setContentPane(root);

        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(AZUL_PRIMARIO);
        barraSuperior.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel textosHeader = new JPanel(new GridLayout(2, 1, 0, 2));
        textosHeader.setOpaque(false);
        JLabel titulo = new JLabel("PATITAS DECIDE");
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Sistema de apoyo a decisiones veterinarias y asignación presupuestal");
        subtitulo.setFont(FUENTE_SUBTITULO);
        subtitulo.setForeground(new Color(0xBF, 0xDB, 0xFE));

        textosHeader.add(titulo);
        textosHeader.add(subtitulo);

        JButton btnExportar = new JButton("Exportar reporte (.txt)");
        estilizarBotonSecundario(btnExportar);
        btnExportar.addActionListener(e -> exportarReporte());

        barraSuperior.add(textosHeader, BorderLayout.WEST);
        barraSuperior.add(btnExportar, BorderLayout.EAST);
        root.add(barraSuperior, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FUENTE_BOLD);
        tabs.setBackground(BLANCO_TARJETA);
        tabs.addTab("1. Carga de Datos (ETL)", crearPanelCargaEtl());
        tabs.addTab("2. Tablero e Indicadores", crearPanelTablero());
        tabs.addTab("3. Ranking y Explicación", crearPanelRanking());
        tabs.addTab("4. Escenarios y Parámetros", crearPanelEscenarios());

        root.add(tabs, BorderLayout.CENTER);
    }

    private JPanel crearPanelCargaEtl() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(FONDO_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        estilizarTarjeta(top);

        JButton btnSeleccionarCsv = new JButton("Cargar archivo CSV...");
        estilizarBotonPrimario(btnSeleccionarCsv);

        JCheckBox chkReemplazar = new JCheckBox("Reemplazar casos anteriores en BD", true);
        chkReemplazar.setFont(FUENTE_NORMAL);
        chkReemplazar.setBackground(BLANCO_TARJETA);
        chkReemplazar.setForeground(TEXTO_OSCURO);

        lblResumenEtl = new JLabel("Sin cargas ejecutadas en esta sesión.");
        lblResumenEtl.setFont(FUENTE_BOLD);
        lblResumenEtl.setForeground(TEXTO_SECUNDARIO);

        btnSeleccionarCsv.addActionListener(e -> seleccionarYProcesarCsv(chkReemplazar.isSelected()));

        top.add(btnSeleccionarCsv);
        top.add(chkReemplazar);
        top.add(lblResumenEtl);

        modeloAnomalias = new DefaultTableModel(
                new Object[]{"Fila CSV", "ID Raw", "Nombre Raw", "Motivo de Rechazo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAnomalias = new JTable(modeloAnomalias);
        estilizarTabla(tablaAnomalias, -1);

        JScrollPane scrollAnomalias = new JScrollPane(tablaAnomalias);
        scrollAnomalias.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1, true),
                BorderFactory.createTitledBorder("Anomalías detectadas durante la carga ETL")
        ));
        scrollAnomalias.getViewport().setBackground(BLANCO_TARJETA);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollAnomalias, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelTablero() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(FONDO_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 10, 10, 10));

        JPanel gridTarjetas = new JPanel(new GridLayout(2, 3, 12, 12));
        gridTarjetas.setOpaque(false);

        lblCriticos = crearTarjeta(gridTarjetas, "Casos críticos pendientes (gravedad ≥ 4)");
        lblCoberturaPresupuesto = crearTarjeta(gridTarjetas, "Cobertura del presupuesto (%)");
        lblCasosCubiertos = crearTarjeta(gridTarjetas, "Casos cubiertos (%)");
        lblCostoMedio = crearTarjeta(gridTarjetas, "Costo medio por caso ($)");
        lblDiasPromedio = crearTarjeta(gridTarjetas, "Días promedio sin atención");

        panelAlertaTablero = new JPanel(new BorderLayout());
        estilizarTarjeta(panelAlertaTablero);
        lblAlertaTablero = new JLabel("Estado: Listo", JLabel.CENTER);
        lblAlertaTablero.setFont(FUENTE_BOLD);
        panelAlertaTablero.add(lblAlertaTablero, BorderLayout.CENTER);
        gridTarjetas.add(panelAlertaTablero);

        datasetGrafica = new DefaultCategoryDataset();
        JFreeChart chart = ChartFactory.createBarChart(
                "Puntuación de Prioridad por Caso",
                "Caso",
                "Puntuación (0-100)",
                datasetGrafica
        );
        estilizarGrafica(chart);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(600, 320));
        chartPanel.setBackground(BLANCO_TARJETA);
        chartPanel.setBorder(bordeTarjeta());

        panel.add(gridTarjetas, BorderLayout.NORTH);
        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }

    private void estilizarGrafica(JFreeChart chart) {
        chart.setBackgroundPaint(BLANCO_TARJETA);
        chart.getTitle().setFont(FUENTE_SECCION);
        chart.getTitle().setPaint(TEXTO_OSCURO);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(0xF8, 0xFA, 0xFC));
        plot.setRangeGridlinePaint(new Color(0xE2, 0xE8, 0xF0));
        plot.setOutlinePaint(BORDE_SUAVE);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, AZUL_ACENTO);
        renderer.setShadowVisible(false);

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setLabelFont(FUENTE_BOLD);
        domainAxis.setTickLabelFont(FUENTE_NORMAL);
        domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);

        plot.getRangeAxis().setLabelFont(FUENTE_BOLD);
        plot.getRangeAxis().setTickLabelFont(FUENTE_NORMAL);
    }

    private JLabel crearTarjeta(JPanel contenedor, String titulo) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        estilizarTarjeta(card);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FUENTE_NORMAL);
        lblTitulo.setForeground(TEXTO_SECUNDARIO);

        JLabel lblValor = new JLabel("0");
        lblValor.setFont(FUENTE_METRICA);
        lblValor.setForeground(AZUL_PRIMARIO);

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        contenedor.add(card);
        return lblValor;
    }

    private JPanel crearPanelRanking() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(FONDO_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 10, 10, 10));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        estilizarTarjeta(filtros);

        JLabel lblEspecie = new JLabel("Especie:");
        lblEspecie.setFont(FUENTE_BOLD);
        lblEspecie.setForeground(TEXTO_OSCURO);

        cmbEspecie = new JComboBox<>(new String[]{"Todas", "perro", "gato", "otro"});
        cmbEspecie.setFont(FUENTE_NORMAL);

        JLabel lblGravedad = new JLabel("Gravedad mínima:");
        lblGravedad.setFont(FUENTE_BOLD);
        lblGravedad.setForeground(TEXTO_OSCURO);

        cmbGravedadMin = new JComboBox<>(new String[]{"Todas (1+)", "2+", "3+", "4+", "5"});
        cmbGravedadMin.setFont(FUENTE_NORMAL);

        JButton btnAplicarFiltros = new JButton("Aplicar filtros");
        estilizarBotonPrimario(btnAplicarFiltros);
        btnAplicarFiltros.addActionListener(e -> refrescarRanking());

        filtros.add(lblEspecie);
        filtros.add(cmbEspecie);
        filtros.add(lblGravedad);
        filtros.add(cmbGravedadMin);
        filtros.add(btnAplicarFiltros);

        modeloRanking = new DefaultTableModel(
                new Object[]{"ID", "Nombre", "Especie", "Gravedad", "Días sin at.", "Costo ($)", "Prioridad", "Decisión"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaRanking = new JTable(modeloRanking);
        estilizarTabla(tablaRanking, 7);
        if (tablaRanking.getColumnModel().getColumnCount() > 7) {
            tablaRanking.getColumnModel().getColumn(7).setPreferredWidth(210);
        }
        tablaRanking.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarExplicacionFilaSeleccionada();
            }
        });

        txtExplicacion = new JTextArea(4, 60);
        txtExplicacion.setEditable(false);
        txtExplicacion.setLineWrap(true);
        txtExplicacion.setWrapStyleWord(true);
        txtExplicacion.setFont(FUENTE_NORMAL);
        txtExplicacion.setForeground(TEXTO_OSCURO);
        txtExplicacion.setBackground(BLANCO_TARJETA);
        txtExplicacion.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scrollExplicacion = new JScrollPane(txtExplicacion);
        scrollExplicacion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1, true),
                BorderFactory.createTitledBorder("Explicación del caso seleccionado")
        ));

        JScrollPane scrollTabla = new JScrollPane(tablaRanking);
        scrollTabla.setBorder(BorderFactory.createLineBorder(BORDE_SUAVE, 1, true));
        scrollTabla.getViewport().setBackground(BLANCO_TARJETA);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setOpaque(false);
        centro.add(scrollTabla, BorderLayout.CENTER);
        centro.add(scrollExplicacion, BorderLayout.SOUTH);

        panel.add(filtros, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelEscenarios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(FONDO_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 10));
        estilizarTarjeta(form);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1, true),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder("Parámetros del modelo y presupuesto"),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                )
        ));

        txtPresupuesto = new JTextField(String.valueOf(config.getPresupuestoSemanal()));
        txtFactorCosto = new JTextField(String.valueOf(config.getFactorCosto()));
        txtPesoGravedad = new JTextField(String.valueOf(config.getPesoGravedad()));
        txtPesoDias = new JTextField(String.valueOf(config.getPesoDiasSinAtencion()));
        txtPesoVuln = new JTextField(String.valueOf(config.getPesoVulnerabilidad()));
        txtPesoRiesgo = new JTextField(String.valueOf(config.getPesoRiesgoSanitario()));

        for (JTextField campo : new JTextField[]{
                txtPresupuesto, txtFactorCosto, txtPesoGravedad, txtPesoDias, txtPesoVuln, txtPesoRiesgo
        }) {
            campo.setFont(FUENTE_NORMAL);
        }

        form.add(crearEtiquetaCampo("Presupuesto semanal ($):"));
        form.add(txtPresupuesto);
        form.add(crearEtiquetaCampo("Factor de costo (ej. 1.2):"));
        form.add(txtFactorCosto);

        form.add(crearEtiquetaCampo("Peso gravedad:"));
        form.add(txtPesoGravedad);
        form.add(crearEtiquetaCampo("Peso días sin atención:"));
        form.add(txtPesoDias);

        form.add(crearEtiquetaCampo("Peso vulnerabilidad:"));
        form.add(txtPesoVuln);
        form.add(crearEtiquetaCampo("Peso riesgo sanitario:"));
        form.add(txtPesoRiesgo);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        acciones.setOpaque(false);

        JButton btnEvaluar = new JButton("Aplicar parámetros y recalcular");
        estilizarBotonPrimario(btnEvaluar);

        JButton btnComparar = new JButton("Comparar 3 escenarios (Base, +Presupuesto, Costos +20%)");
        estilizarBotonSecundario(btnComparar);

        btnEvaluar.addActionListener(e -> aplicarParametrosYEvaluar());
        btnComparar.addActionListener(e -> compararTresEscenarios());

        acciones.add(btnEvaluar);
        acciones.add(btnComparar);

        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.setOpaque(false);
        norte.add(form, BorderLayout.CENTER);
        norte.add(acciones, BorderLayout.SOUTH);

        txtComparacionEscenarios = new JTextArea();
        txtComparacionEscenarios.setEditable(false);
        txtComparacionEscenarios.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtComparacionEscenarios.setBackground(BLANCO_TARJETA);
        txtComparacionEscenarios.setForeground(TEXTO_OSCURO);
        txtComparacionEscenarios.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scrollEscenarios = new JScrollPane(txtComparacionEscenarios);
        scrollEscenarios.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1, true),
                BorderFactory.createTitledBorder("Resultados y comparación de escenarios")
        ));

        panel.add(norte, BorderLayout.NORTH);
        panel.add(scrollEscenarios, BorderLayout.CENTER);
        return panel;
    }

    private JLabel crearEtiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_BOLD);
        lbl.setForeground(TEXTO_OSCURO);
        return lbl;
    }

    private void seleccionarYProcesarCsv(boolean reemplazarAnteriores) {
        JFileChooser chooser = new JFileChooser(new File("data"));
        int opcion = chooser.showOpenDialog(this);
        if (opcion == JFileChooser.APPROVE_OPTION) {
            try {
                File archivo = chooser.getSelectedFile();
                ResultadoEtl res = etlService.procesarCsv(archivo, reemplazarAnteriores);

                lblResumenEtl.setText(String.format(
                        "Carga #%d (%s) -> Leídos: %d | Válidos: %d | Rechazados: %d",
                        res.getIdCarga(), res.getNombreArchivo(),
                        res.getTotalLeidos(), res.getTotalValidos(), res.getTotalRechazados()
                ));
                lblResumenEtl.setForeground(TEXTO_OSCURO);

                modeloAnomalias.setRowCount(0);
                for (AnomaliaETL a : res.getAnomalias()) {
                    modeloAnomalias.addRow(new Object[]{
                            a.getFilaCsv(), a.getIdCasoRaw(), a.getNombreRaw(), a.getMotivoRechazo()
                    });
                }

                cargarDatosDesdeBd();
                JOptionPane.showMessageDialog(this, "ETL completado correctamente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error en ETL: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cargarDatosDesdeBd() {
        casosActuales = casoRepository.obtenerCasosPendientes();
        recalcularTodo();
    }

    private void aplicarParametrosYEvaluar() {
        try {
            double presupuesto = Double.parseDouble(txtPresupuesto.getText().trim());
            double factor = Double.parseDouble(txtFactorCosto.getText().trim());
            double pGrav = Double.parseDouble(txtPesoGravedad.getText().trim());
            double pDias = Double.parseDouble(txtPesoDias.getText().trim());
            double pVuln = Double.parseDouble(txtPesoVuln.getText().trim());
            double pRiesgo = Double.parseDouble(txtPesoRiesgo.getText().trim());

            if (presupuesto < 0 || factor <= 0) {
                throw new IllegalArgumentException("Presupuesto debe ser >= 0 y factor de costo > 0.");
            }
            double sumaPesos = pGrav + pDias + pVuln + pRiesgo;
            if (Math.abs(sumaPesos - 1.0) > 0.01) {
                throw new IllegalArgumentException(
                        String.format(Locale.US, "La suma de pesos debe ser 1.0 (actual: %.2f).", sumaPesos)
                );
            }

            config.setPresupuestoSemanal(presupuesto);
            config.setFactorCosto(factor);
            config.setPesoGravedad(pGrav);
            config.setPesoDiasSinAtencion(pDias);
            config.setPesoVulnerabilidad(pVuln);
            config.setPesoRiesgoSanitario(pRiesgo);

            recalcularTodo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Parámetros inválidos: " + ex.getMessage(),
                    "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void recalcularTodo() {
        evaluacionesActuales = presupuestoSelector.evaluarCasos(casosActuales, config);
        ResumenIndicadores ind = indicadoresService.calcular(evaluacionesActuales, config);

        lblCriticos.setText(String.valueOf(ind.getCasosCriticosPendientes()));
        lblCoberturaPresupuesto.setText(ind.getCoberturaPresupuestoPct() + "%");
        lblCasosCubiertos.setText(ind.getCasosCubiertosPct() + "%");
        lblCostoMedio.setText(String.format(Locale.US, "$%.2f", ind.getCostoMedioPorCaso()));
        lblDiasPromedio.setText(ind.getDiasPromedioSinAtencion() + " días");

        boolean hayAlertaSinCobertura = evaluacionesActuales.stream()
                .anyMatch(ev -> "PRIORIDAD_ALTA_SIN_COBERTURA".equals(ev.getEstadoDecision()));

        if (ind.isDatosInsuficientes()) {
            lblAlertaTablero.setText("AVISO: Menos de 3 casos válidos");
            lblAlertaTablero.setForeground(ALERTA_FG);
            panelAlertaTablero.setBackground(ALERTA_BG);
        } else if (hayAlertaSinCobertura) {
            lblAlertaTablero.setText("ALERTA: Caso de prioridad alta sin cobertura");
            lblAlertaTablero.setForeground(EMERGENCIA_FG);
            panelAlertaTablero.setBackground(EMERGENCIA_BG);
        } else {
            lblAlertaTablero.setText("Estado: Evaluación actualizada");
            lblAlertaTablero.setForeground(CUBIERTO_FG);
            panelAlertaTablero.setBackground(CUBIERTO_BG);
        }

        datasetGrafica.clear();
        for (ResultadoEvaluacion ev : evaluacionesActuales) {
            datasetGrafica.addValue(
                    ev.getPuntuacion(),
                    "Prioridad",
                    "#" + ev.getCaso().getIdCaso() + " " + ev.getCaso().getNombre()
            );
        }

        refrescarRanking();
    }

    private void refrescarRanking() {
        String especieFiltro = (String) cmbEspecie.getSelectedItem();
        String gravFiltro = (String) cmbGravedadMin.getSelectedItem();
        int minGravedad = 1;
        if (gravFiltro != null && !gravFiltro.startsWith("Todas")) {
            minGravedad = Integer.parseInt(gravFiltro.replace("+", ""));
        }

        modeloRanking.setRowCount(0);
        for (ResultadoEvaluacion ev : evaluacionesActuales) {
            CasoAnimal c = ev.getCaso();
            boolean pasaEspecie = especieFiltro == null || "Todas".equalsIgnoreCase(especieFiltro)
                    || c.getEspecie().equalsIgnoreCase(especieFiltro);
            boolean pasaGravedad = c.getGravedad() >= minGravedad;

            if (pasaEspecie && pasaGravedad) {
                modeloRanking.addRow(new Object[]{
                        c.getIdCaso(),
                        c.getNombre(),
                        c.getEspecie(),
                        c.getGravedad(),
                        c.getDiasSinAtencion(),
                        String.format(Locale.US, "%.2f", ev.getCostoAjustado()),
                        String.format(Locale.US, "%.1f", ev.getPuntuacion()),
                        ev.getEstadoDecision()
                });
            }
        }

        estilizarTabla(tablaRanking, 7);
        if (tablaRanking.getColumnModel().getColumnCount() > 7) {
            tablaRanking.getColumnModel().getColumn(7).setPreferredWidth(210);
        }

        if (modeloRanking.getRowCount() > 0) {
            tablaRanking.setRowSelectionInterval(0, 0);
            mostrarExplicacionFilaSeleccionada();
        } else {
            txtExplicacion.setText("No hay casos que cumplan con los filtros seleccionados.");
        }
    }

    private void mostrarExplicacionFilaSeleccionada() {
        int fila = tablaRanking.getSelectedRow();
        if (fila < 0) {
            return;
        }
        int idCaso = (int) modeloRanking.getValueAt(fila, 0);
        for (ResultadoEvaluacion ev : evaluacionesActuales) {
            if (ev.getCaso().getIdCaso() == idCaso) {
                txtExplicacion.setText(ev.getExplicacion());
                break;
            }
        }
    }

    private void compararTresEscenarios() {
        if (casosActuales.isEmpty()) {
            txtComparacionEscenarios.setText("No hay casos cargados en la base de datos para comparar escenarios.");
            return;
        }
        double presupuestoBase = config.getPresupuestoSemanal() > 0 ? config.getPresupuestoSemanal() : 2500.0;
        String texto = escenarioService.compararEscenarios(casosActuales, config, presupuestoBase);
        txtComparacionEscenarios.setText(texto);
    }

    private void exportarReporte() {
        JFileChooser chooser = new JFileChooser(new File("data"));
        chooser.setSelectedFile(new File("data/reporte_patitas_decide.txt"));
        int opcion = chooser.showSaveDialog(this);
        if (opcion == JFileChooser.APPROVE_OPTION) {
            File destino = chooser.getSelectedFile();
            try (PrintWriter pw = new PrintWriter(new FileWriter(destino, StandardCharsets.UTF_8))) {
                pw.println("============================================================");
                pw.println("      PATITAS DECIDE - REPORTE DE PRIORIZACIÓN VETERINARIA");
                pw.println("============================================================");
                pw.println("Fecha generación: " + LocalDateTime.now());
                pw.printf(Locale.US, "Presupuesto semanal: $%.2f | Factor costo: %.2f%n",
                        config.getPresupuestoSemanal(), config.getFactorCosto());
                pw.println("------------------------------------------------------------");
                int pos = 1;
                for (ResultadoEvaluacion ev : evaluacionesActuales) {
                    pw.printf(Locale.US, "%d. [%s] %s (ID %d) - Prioridad: %.1f - Costo: $%.2f%n   %s%n",
                            pos++, ev.getEstadoDecision(), ev.getCaso().getNombre(),
                            ev.getCaso().getIdCaso(), ev.getPuntuacion(),
                            ev.getCostoAjustado(), ev.getExplicacion());
                }
                pw.println("============================================================");
                JOptionPane.showMessageDialog(this, "Reporte guardado en:\n" + destino.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al exportar: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}