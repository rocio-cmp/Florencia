package com.florencia.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/** Colores y tipografías de Florencia (tomados del diseño de referencia: rosa pastel y blanco). */
public final class Tema {

    // Paleta
    public static final Color ROSA = new Color(0xE8, 0x54, 0x7E);          // botones y acentos
    public static final Color ROSA_OSCURO = new Color(0xD3, 0x3F, 0x6B);   // hover
    public static final Color ROSA_CLARO = new Color(0xFB, 0xE6, 0xEA);    // fondos suaves
    public static final Color ROSA_PALIDO = new Color(0xFD, 0xF3, 0xF5);
    public static final Color HERO_A = new Color(0xF7, 0xD6, 0xDC);
    public static final Color HERO_B = new Color(0xFA, 0xE9, 0xEB);
    public static final Color TEXTO = new Color(0x2B, 0x2B, 0x2B);
    public static final Color GRIS = new Color(0x77, 0x77, 0x77);
    public static final Color BORDE = new Color(0xEC, 0xE4, 0xE6);
    public static final Color BLANCO = Color.WHITE;
    public static final Color VERDE = new Color(0x7A, 0xA5, 0x6B);

    private static final String FAMILIA_SERIF = elegir("Playfair Display", "Georgia", "Times New Roman", "Serif");
    private static final String FAMILIA_SANS = elegir("Segoe UI", "Helvetica Neue", "Arial", "SansSerif");

    private Tema() {
    }

    private static String elegir(String... nombres) {
        Set<String> disponibles = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String n : nombres) {
            if (disponibles.contains(n)) {
                return n;
            }
        }
        return nombres[nombres.length - 1];
    }

    public static Font serif(int estilo, float tamano) {
        return new Font(FAMILIA_SERIF, estilo, 1).deriveFont(tamano);
    }

    public static Font sans(int estilo, float tamano) {
        return new Font(FAMILIA_SANS, estilo, 1).deriveFont(tamano);
    }

    /** Aplica el look and feel Nimbus teñido de rosa, la tipografía y los colores base a todos los componentes. */
    public static void aplicarGlobal() {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // si Nimbus no está disponible se usa el aspecto por defecto
        }
        UIManager.put("nimbusBase", new Color(0xC94A70));
        UIManager.put("nimbusFocus", ROSA);
        UIManager.put("nimbusSelectionBackground", ROSA);
        UIManager.put("control", BLANCO);
        UIManager.put("nimbusLightBackground", BLANCO);
        UIManager.put("text", TEXTO);

        FontUIResource normal = new FontUIResource(sans(Font.PLAIN, 13f));
        UIManager.put("defaultFont", normal);
        for (Object clave : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (clave != null && clave.toString().endsWith(".font")) {
                UIManager.put(clave, normal);
            }
        }
        UIManager.put("OptionPane.background", BLANCO);
        UIManager.put("Panel.background", BLANCO);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("ToolTip.background", ROSA_CLARO);
        UIManager.put("ToolTip.foreground", TEXTO);
    }
}
