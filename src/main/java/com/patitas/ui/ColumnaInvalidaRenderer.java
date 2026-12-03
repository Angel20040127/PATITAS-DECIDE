package com.patitas.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class ColumnaInvalidaRenderer extends DefaultTableCellRenderer {
    private static final Color ROJO_FONDO = new Color(254, 202, 202);
    private static final Color ROJO_TEXTO = new Color(153, 27, 27);
    private static final Color MOTIVO_FONDO = new Color(255, 245, 245);
    private static final Color TEXTO_NORMAL = new Color(31, 41, 55);

    private final int indiceColumnaErrores;

    public ColumnaInvalidaRenderer(int indiceColumnaErrores) {
        this.indiceColumnaErrores = indiceColumnaErrores;
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        String colActual = normalizarNombreColumna(table.getColumnName(column));
        String rawErrores = "";
        if (indiceColumnaErrores >= 0 && indiceColumnaErrores < table.getColumnCount()) {
            Object valErr = table.getValueAt(row, indiceColumnaErrores);
            rawErrores = valErr != null ? valErr.toString() : "";
        }

        Set<String> columnasMal = Arrays.stream(rawErrores.split(","))
                .map(this::normalizarNombreColumna)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        boolean estaColumnaMal = columnasMal.contains(colActual);

        if (estaColumnaMal) {
            c.setBackground(ROJO_FONDO);
            c.setForeground(ROJO_TEXTO);
            c.setFont(c.getFont().deriveFont(Font.BOLD));
        } else if ("motivo_rechazo".equals(colActual) && !columnasMal.isEmpty()) {
            c.setBackground(isSelected ? table.getSelectionBackground() : MOTIVO_FONDO);
            c.setForeground(ROJO_TEXTO);
            c.setFont(c.getFont().deriveFont(Font.PLAIN));
        } else {
            c.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            c.setForeground(isSelected ? table.getSelectionForeground() : TEXTO_NORMAL);
            c.setFont(c.getFont().deriveFont(Font.PLAIN));
        }

        return c;
    }

    private String normalizarNombreColumna(String nombre) {
        if (nombre == null) {
            return "";
        }
        return nombre.trim()
                .toLowerCase()
                .replace(" ", "_")
                .replace(".", "");
    }
}