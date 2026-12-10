
package com.florencia.ui;

import com.florencia.controlador.PedidoController;
import com.florencia.controlador.ProductoController;
import com.florencia.controlador.UsuarioController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

/** Ventana de administración con pestañas: pedidos, productos y usuarios. */
public class AdminFrame extends JFrame {

    public AdminFrame(MainFrame ventana, String nombreAdministrador, PedidoController pedidoController,
                      ProductoController productoController, UsuarioController usuarioController) {
        super("Florencia – Panel de administración");

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(ventana);
        getContentPane().setBackground(Tema.BLANCO);
        setLayout(new BorderLayout());

        PanelRedondeado banda = new PanelRedondeado(
                0, null, null,
                new FlowLayout(FlowLayout.LEFT, 24, 14)
        );

        banda.conDegradado(Tema.HERO_A, Tema.HERO_B);
        banda.add(new JLabel(Iconos.crear(Iconos.Tipo.ROSA, 34, Tema.ROSA)));
        banda.add(Ui.etiqueta(
                "Panel de administración",
                Tema.serif(Font.PLAIN, 26f),
                Tema.TEXTO
        ));
        banda.add(Ui.etiqueta(
                "Sesión: " + nombreAdministrador,
                Tema.sans(Font.PLAIN, 12.5f),
                Tema.GRIS
        ));

        add(banda, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Tema.sans(Font.BOLD, 13f));

        pestanas.addTab(
                "Pedidos",
                new PedidosPanel(ventana, pedidoController, true)
        );

        pestanas.addTab(
                "Productos",
                new ProductosAdminPanel(ventana, productoController)
        );

        pestanas.addTab(
                "Usuarios",
                new UsuariosAdminPanel(ventana, usuarioController)
        );

        add(pestanas, BorderLayout.CENTER);
    }
}
