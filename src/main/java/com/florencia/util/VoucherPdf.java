package com.florencia.util;

import com.florencia.decorador.ExtraTipo;
import com.florencia.modelo.DetallePedido;
import com.florencia.modelo.MetodoPago;
import com.florencia.modelo.Pedido;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Genera el voucher (comprobante) de un pedido en formato PDF sin usar librerías externas:
 * arma a mano el archivo PDF (objetos, tabla xref y trailer) con fuente Helvetica estándar.
 */
public final class VoucherPdf {

    private static final Charset WIN1252 = Charset.forName("windows-1252");
    private static final double ANCHO = 595, ALTO = 842;
    private static final String ROSA = "0.910 0.329 0.494";
    private static final String ROSA_CLARO = "0.984 0.902 0.918";
    private static final String TEXTO = "0.17 0.17 0.17";
    private static final String GRIS = "0.47 0.47 0.47";

    private final StringBuilder c = new StringBuilder();

    private VoucherPdf() {
    }

    /** Crea el PDF del pedido en el archivo indicado. El pedido debe traer sus detalles cargados. */
    public static File generar(Pedido p, File destino) throws IOException {
        VoucherPdf v = new VoucherPdf();
        v.dibujar(p);
        byte[] pdf = v.empaquetar();
        File padre = destino.getAbsoluteFile().getParentFile();
        if (padre != null && !padre.exists() && !padre.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + padre);
        }
        try (OutputStream out = new FileOutputStream(destino)) {
            out.write(pdf);
        }
        return destino;
    }

    public static String nombreSugerido(Pedido p) {
        return "Voucher_Florencia_Pedido_" + String.format("%05d", p.getId()) + ".pdf";
    }

    // ------------------------------------------------------------------ dibujo
    private static String n(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    /** y se mide desde ARRIBA de la hoja para escribir más fácil. */
    private void rect(double x, double yArriba, double w, double h, String rgb) {
        c.append(rgb).append(" rg ").append(n(x)).append(' ').append(n(ALTO - yArriba - h)).append(' ')
                .append(n(w)).append(' ').append(n(h)).append(" re f\n");
    }

    private void linea(double x1, double x2, double yArriba, String rgb) {
        c.append(rgb).append(" RG 0.6 w ").append(n(x1)).append(' ').append(n(ALTO - yArriba)).append(" m ")
                .append(n(x2)).append(' ').append(n(ALTO - yArriba)).append(" l S\n");
    }

    private static double ancho(String s, double size, boolean negrita) {
        double total = 0;
        for (char ch : s.toCharArray()) {
            double w;
            if (Character.isDigit(ch)) {
                w = .556;
            } else if (ch == '.' || ch == ',' || ch == ' ' || ch == '/' || ch == ':' || ch == '|') {
                w = .278;
            } else if (ch == '-') {
                w = .333;
            } else if (Character.isUpperCase(ch)) {
                w = .68;
            } else if (ch == 'i' || ch == 'l' || ch == 't' || ch == 'f' || ch == 'j') {
                w = .26;
            } else if (ch == 'm' || ch == 'w') {
                w = .8;
            } else {
                w = .53;
            }
            total += w * (negrita ? 1.05 : 1.0);
        }
        return total * size;
    }

    private void texto(String t, double x, double yArriba, double size, boolean negrita, String rgb, boolean derecha) {
        double px = derecha ? x - ancho(t, size, negrita) : x;
        c.append("BT ").append(rgb).append(" rg /").append(negrita ? "F2" : "F1").append(' ').append(n(size))
                .append(" Tf ").append(n(px)).append(' ').append(n(ALTO - yArriba)).append(" Td (")
                .append(esc(t)).append(") Tj ET\n");
    }

    private static List<String> partir(String texto, int max) {
        List<String> lineas = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        for (String palabra : texto.split(" ")) {
            if (actual.length() + palabra.length() + 1 > max && actual.length() > 0) {
                lineas.add(actual.toString());
                actual = new StringBuilder();
            }
            if (actual.length() > 0) {
                actual.append(' ');
            }
            actual.append(palabra);
        }
        if (actual.length() > 0) {
            lineas.add(actual.toString());
        }
        return lineas;
    }

    private void dibujar(Pedido p) {
        final double m = 44, d = ANCHO - 44;

        // cabecera rosada
        rect(0, 0, ANCHO, 108, ROSA);
        texto("Florencia", m, 58, 30, true, "1 1 1", false);
        texto("flores con amor", m, 78, 11, false, "1 0.93 0.95", false);
        texto("COMPROBANTE DE PEDIDO", d, 50, 13, true, "1 1 1", true);
        texto("N° " + String.format("%05d", p.getId()), d, 72, 20, true, "1 1 1", true);

        // datos generales
        double y = 142;
        rect(m, y - 18, d - m, 94, ROSA_CLARO);
        texto("Fecha del pedido", m + 14, y, 9, false, GRIS, false);
        texto(Formato.fechaHora(p.getFecha()), m + 14, y + 14, 11, true, TEXTO, false);
        texto("Entrega programada", m + 190, y, 9, false, GRIS, false);
        texto(Formato.fecha(p.getFechaEntrega()), m + 190, y + 14, 11, true, TEXTO, false);
        texto("Estado", m + 360, y, 9, false, GRIS, false);
        texto(p.getEstado().getEtiqueta(), m + 360, y + 14, 11, true, TEXTO, false);

        texto("Cliente", m + 14, y + 40, 9, false, GRIS, false);
        texto(nvl(p.getClienteNombre()), m + 14, y + 54, 11, true, TEXTO, false);
        texto("Método de pago", m + 190, y + 40, 9, false, GRIS, false);
        texto(p.getMetodoPago().toString(), m + 190, y + 54, 11, true, TEXTO, false);
        texto("Pago", m + 360, y + 40, 9, false, GRIS, false);
        texto(p.getMetodoPago() == MetodoPago.EFECTIVO ? "Contra entrega" : "PAGADO", m + 360, y + 54, 11, true,
                p.getMetodoPago() == MetodoPago.EFECTIVO ? TEXTO : ROSA, false);

        // entrega
        y = 262;
        texto("DATOS DE ENTREGA", m, y, 10, true, ROSA, false);
        linea(m, d, y + 6, ROSA);
        texto("Recibe:", m, y + 24, 10, false, GRIS, false);
        texto(nvl(p.getReceptor()) + "  |  Tel. " + nvl(p.getTelefono()), m + 56, y + 24, 10, true, TEXTO, false);
        texto("Dirección:", m, y + 40, 10, false, GRIS, false);
        texto(nvl(p.getDireccion()), m + 56, y + 40, 10, true, TEXTO, false);
        double siguiente = y + 58;
        if (p.getMensajeTarjeta() != null) {
            texto("Tarjeta:", m, siguiente, 10, false, GRIS, false);
            List<String> msg = partir("\"" + p.getMensajeTarjeta() + "\"", 78);
            for (int i = 0; i < Math.min(msg.size(), 3); i++) {
                texto(msg.get(i), m + 56, siguiente + i * 13, 10, false, TEXTO, false);
            }
            siguiente += Math.min(msg.size(), 3) * 13 + 4;
        }

        // tabla de productos
        y = siguiente + 22;
        texto("DETALLE", m, y, 10, true, ROSA, false);
        linea(m, d, y + 6, ROSA);
        y += 24;
        texto("Producto", m, y, 9, true, GRIS, false);
        texto("Cant.", 360, y, 9, true, GRIS, true);
        texto("P. unit.", 450, y, 9, true, GRIS, true);
        texto("Subtotal", d, y, 9, true, GRIS, true);
        y += 8;
        linea(m, d, y, "0.85 0.85 0.85");
        y += 18;

        int mostrados = 0;
        for (DetallePedido det : p.getDetalles()) {
            if (y > 700) {
                break;
            }
            List<String> desc = partir(det.getDescripcion(), 56);
            for (int i = 0; i < desc.size(); i++) {
                texto(desc.get(i), m, y + i * 12, 10, i == 0, TEXTO, false);
            }
            texto(String.valueOf(det.getCantidad()), 360, y, 10, false, TEXTO, true);
            texto(Formato.dinero(det.getPrecioUnitario()), 450, y, 10, false, TEXTO, true);
            texto(Formato.dinero(det.getSubtotal()), d, y, 10, true, TEXTO, true);
            double alto = desc.size() * 12;
            if (!det.getExtras().isEmpty()) {
                StringBuilder ex = new StringBuilder("Extras: ");
                for (int i = 0; i < det.getExtras().size(); i++) {
                    ex.append(i > 0 ? ", " : "").append(ExtraTipo.valueOf(det.getExtras().get(i)).getNombre());
                }
                texto(ex.toString(), m, y + alto, 8.5, false, GRIS, false);
                alto += 11;
            }
            y += alto + 10;
            linea(m, d, y - 6, "0.93 0.93 0.93");
            mostrados++;
        }
        if (mostrados < p.getDetalles().size()) {
            texto("... y " + (p.getDetalles().size() - mostrados) + " producto(s) más", m, y, 9, false, GRIS, false);
            y += 14;
        }

        // totales
        y += 14;
        double xe = 400;
        texto("Subtotal", xe, y, 10, false, GRIS, false);
        texto(Formato.dinero(p.getSubtotal()), d, y, 10, false, TEXTO, true);
        y += 16;
        if (p.getDescuento().signum() > 0) {
            texto("Descuento" + (p.getCuponCodigo() != null ? " (" + p.getCuponCodigo() + ")" : ""), xe, y, 10, false, GRIS, false);
            texto("- " + Formato.dinero(p.getDescuento()), d, y, 10, false, TEXTO, true);
            y += 16;
        }
        texto("Envío", xe, y, 10, false, GRIS, false);
        texto(p.getEnvio().signum() == 0 ? "Gratis" : Formato.dinero(p.getEnvio()), d, y, 10, false, TEXTO, true);
        y += 12;
        rect(xe - 12, y, d - xe + 12, 30, ROSA);
        texto("TOTAL", xe, y + 20, 12, true, "1 1 1", false);
        texto(Formato.dinero(p.getTotal()), d - 8, y + 20, 14, true, "1 1 1", true);

        // pie
        linea(m, d, 778, "0.85 0.85 0.85");
        texto("¡Gracias por elegir Florencia!", ANCHO / 2 - ancho("¡Gracias por elegir Florencia!", 12, true) / 2, 800, 12, true, ROSA, false);
        String pie = "Lima, Av. Las Flores 15  |  +51 1 234 5678  |  info@florencia.pe";
        texto(pie, ANCHO / 2 - ancho(pie, 9, false) / 2, 816, 9, false, GRIS, false);
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    // ------------------------------------------------------------------ estructura PDF
    private byte[] empaquetar() throws IOException {
        byte[] contenido = c.toString().getBytes(WIN1252);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        escribir(out, "%PDF-1.4\n");
        objeto(out, offsets, "<< /Type /Catalog /Pages 2 0 R >>");
        objeto(out, offsets, "<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
        objeto(out, offsets, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 6 0 R "
                + "/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> >>");
        objeto(out, offsets, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        objeto(out, offsets, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");

        offsets.add(out.size());
        escribir(out, "6 0 obj\n<< /Length " + contenido.length + " >>\nstream\n");
        out.write(contenido);
        escribir(out, "\nendstream\nendobj\n");

        int xref = out.size();
        escribir(out, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int off : offsets) {
            escribir(out, String.format(Locale.US, "%010d 00000 n \n", off));
        }
        escribir(out, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static void objeto(ByteArrayOutputStream out, List<Integer> offsets, String cuerpo) throws IOException {
        offsets.add(out.size());
        escribir(out, (offsets.size()) + " 0 obj\n" + cuerpo + "\nendobj\n");
    }

    private static void escribir(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(WIN1252));
    }
}
