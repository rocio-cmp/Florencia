package com.florencia.ui;

import com.florencia.modelo.Pedido;
import com.florencia.util.VoucherPdf;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;

/** Crea el voucher PDF en la carpeta Florencia/vouchers del usuario y lo abre con el visor del sistema. */
public final class Vouchers {

    private Vouchers() {
    }

    public static File carpeta() {
        return new File(System.getProperty("user.home"), "Florencia" + File.separator + "vouchers");
    }

    public static File generar(Pedido pedido) throws IOException {
        return VoucherPdf.generar(pedido, new File(carpeta(), VoucherPdf.nombreSugerido(pedido)));
    }

    /** @return true si se pudo abrir con el visor de PDF del sistema. */
    public static boolean abrir(File pdf) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(pdf);
                return true;
            }
        } catch (IOException | RuntimeException e) {
            // se informa al usuario con la ruta del archivo
        }
        return false;
    }
}
