package com.florencia.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Funciones de ayuda para armar la interfaz a mano. */
public final class Ui {

    private Ui() {
    }

    public static JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente);
        l.setForeground(color);
        return l;
    }

    public static JLabel titulo(String texto, float tam) {
        return etiqueta(texto, Tema.sans(Font.BOLD, tam), Tema.TEXTO);
    }

    public static JLabel tituloSerif(String texto, float tam) {
        return etiqueta(texto, Tema.serif(Font.BOLD, tam), Tema.TEXTO);
    }

    /** Texto con aspecto de enlace (color rosa, cursor de mano). */
    public static JLabel enlace(String texto, Runnable accion) {
        JLabel l = etiqueta(texto, Tema.sans(Font.BOLD, 13f), Tema.ROSA);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { accion.run(); }
        });
        return l;
    }

    public static Component espacioV(int px) {
        return Box.createRigidArea(new Dimension(0, px));
    }

    public static Component espacioH(int px) {
        return Box.createRigidArea(new Dimension(px, 0));
    }

    /** Estilo rosa para tablas: filas altas, encabezado claro y selección suave. */
    public static void estilizarTabla(JTable t) {
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(Tema.ROSA_CLARO);
        t.setSelectionForeground(Tema.TEXTO);
        t.setFont(Tema.sans(Font.PLAIN, 13f));
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 38));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setBackground(Tema.ROSA_CLARO);
                l.setForeground(Tema.TEXTO);
                l.setFont(Tema.sans(Font.BOLD, 12.5f));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 8));
                l.setOpaque(true);
                return l;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, false, r, c);
                l.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 8));
                if (!s) {
                    l.setBackground(r % 2 == 0 ? Color.WHITE : Tema.ROSA_PALIDO);
                }
                return l;
            }
        });
    }
}
