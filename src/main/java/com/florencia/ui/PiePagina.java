package com.florencia.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Pie de página: logo, categorías, información, contacto y derechos. */
public class PiePagina extends JPanel {

    public PiePagina() {
        setLayout(new BorderLayout());
        setBackground(Tema.BLANCO);
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE));

        JPanel columnas = new JPanel(new GridBagLayout());
        columnas.setOpaque(false);
        columnas.setBorder(BorderFactory.createEmptyBorder(34, 40, 22, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;

        c.gridx = 0;
        c.weightx = 1.6;
        columnas.add(columnaMarca(), c);
        c.weightx = 1;
        c.gridx = 1;
        columnas.add(columna("Catálogo", "Ramos", "Monoramos", "Flores en caja", "Composiciones", "Boda", "Regalos"), c);
        c.gridx = 2;
        columnas.add(columna("Clientes", "Delivery y pago", "Devoluciones y cambios", "Cuidado de las flores", "Preguntas frecuentes"), c);
        c.gridx = 3;
        columnas.add(columna("Nosotros", "Sobre la florería", "Nuestros trabajos", "Opiniones", "Contacto"), c);
        c.gridx = 4;
        columnas.add(columnaContacto(), c);
        add(columnas, BorderLayout.CENTER);

        JPanel legal = new JPanel(new BorderLayout());
        legal.setOpaque(false);
        legal.setBorder(BorderFactory.createEmptyBorder(0, 40, 18, 40));
        legal.add(Ui.etiqueta("© 2026 Florencia. Todos los derechos reservados.", Tema.sans(Font.PLAIN, 11f), Tema.GRIS), BorderLayout.WEST);
        JPanel enlaces = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 0));
        enlaces.setOpaque(false);
        enlaces.add(Ui.etiqueta("Política de privacidad", Tema.sans(Font.PLAIN, 11f), Tema.GRIS));
        enlaces.add(Ui.etiqueta("Términos y condiciones", Tema.sans(Font.PLAIN, 11f), Tema.GRIS));
        legal.add(enlaces, BorderLayout.EAST);
        add(legal, BorderLayout.SOUTH);
    }

    private JPanel columnaMarca() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logo.setOpaque(false);
        logo.add(new JLabel(Iconos.crear(Iconos.Tipo.ROSA, 36, Tema.ROSA)));
        JPanel t = new JPanel();
        t.setOpaque(false);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(Ui.etiqueta("Florencia", Tema.serif(Font.PLAIN, 22f), Tema.TEXTO));
        t.add(Ui.etiqueta("flores con amor", Tema.sans(Font.PLAIN, 10f), Tema.GRIS));
        logo.add(t);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        p.add(logo);
        p.add(Ui.espacioV(14));
        JLabel lema = Ui.etiqueta("<html>Creamos ramos que hablan<br>por ti.</html>", Tema.sans(Font.PLAIN, 12f), Tema.TEXTO);
        lema.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lema);
        p.add(Ui.espacioV(16));

        JPanel redes = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        redes.setOpaque(false);
        redes.add(new JLabel(Iconos.crear(Iconos.Tipo.INSTAGRAM, 22, Tema.TEXTO)));
        redes.add(new JLabel(Iconos.crear(Iconos.Tipo.FACEBOOK, 22, Tema.TEXTO)));
        redes.add(new JLabel(Iconos.crear(Iconos.Tipo.WHATSAPP, 22, Tema.TEXTO)));
        redes.setAlignmentX(LEFT_ALIGNMENT);
        p.add(redes);
        return p;
    }

    private JPanel columna(String titulo, String... items) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(0, 28, 0, 0)));
        JLabel t = Ui.etiqueta(titulo, Tema.sans(Font.BOLD, 13f), Tema.TEXTO);
        t.setAlignmentX(LEFT_ALIGNMENT);
        p.add(t);
        p.add(Ui.espacioV(12));
        for (String item : items) {
            JLabel l = Ui.etiqueta(item, Tema.sans(Font.PLAIN, 11.5f), Tema.TEXTO);
            l.setAlignmentX(LEFT_ALIGNMENT);
            p.add(l);
            p.add(Ui.espacioV(8));
        }
        return p;
    }

    private JPanel columnaContacto() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(0, 28, 0, 0)));
        JLabel t = Ui.etiqueta("Contacto", Tema.sans(Font.BOLD, 13f), Tema.TEXTO);
        t.setAlignmentX(LEFT_ALIGNMENT);
        p.add(t);
        p.add(Ui.espacioV(12));
        p.add(filaContacto(Iconos.Tipo.TELEFONO, "+51 967 876 923", "Todos los días de 8:00 a 22:00"));
        p.add(Ui.espacioV(10));
        p.add(filaContacto(Iconos.Tipo.PIN, "Lima, Av. Las Flores 15", null));
        p.add(Ui.espacioV(10));
        p.add(filaContacto(Iconos.Tipo.CORREO, "info@florencia.pe", null));
        return p;
    }

    private JPanel filaContacto(Iconos.Tipo icono, String texto, String secundario) {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        f.setOpaque(false);
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.add(new JLabel(Iconos.crear(icono, 16, Tema.TEXTO)));
        if (secundario == null) {
            f.add(Ui.etiqueta(texto, Tema.sans(Font.PLAIN, 11.5f), Tema.TEXTO));
        } else {
            f.add(Ui.etiqueta("<html><b>" + texto + "</b><br><span style='font-size:9px;color:#777777'>" + secundario + "</span></html>",
                    Tema.sans(Font.PLAIN, 11.5f), Tema.TEXTO));
        }
        return f;
    }
}