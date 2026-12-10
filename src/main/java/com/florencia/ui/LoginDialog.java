package com.florencia.ui;

import com.florencia.controlador.SesionController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Formulario de acceso y de registro de clientes, armado desde cero con componentes propios. */
public class LoginDialog extends JDialog {

    private final MainFrame ventana;
    private final SesionController sesionController;
    private final JPanel contenido = new JPanel(new BorderLayout());

    public LoginDialog(MainFrame ventana, SesionController sesionController) {
        super(ventana, "Florencia – Mi cuenta", true);
        this.ventana = ventana;
        this.sesionController = sesionController;
        setSize(440, 560);
        setLocationRelativeTo(ventana);
        setResizable(false);
        getContentPane().setBackground(Tema.BLANCO);
        setLayout(new BorderLayout());

        PanelRedondeado banda = new PanelRedondeado(0, null, null, new FlowLayout(FlowLayout.CENTER, 10, 14));
        banda.conDegradado(Tema.HERO_A, Tema.HERO_B);
        banda.add(new JLabel(Iconos.crear(Iconos.Tipo.ROSA, 38, Tema.ROSA)));
        banda.add(Ui.etiqueta("Florencia", Tema.serif(Font.PLAIN, 28f), Tema.TEXTO));
        add(banda, BorderLayout.NORTH);

        contenido.setBackground(Tema.BLANCO);
        contenido.setBorder(BorderFactory.createEmptyBorder(22, 36, 26, 36));
        add(contenido, BorderLayout.CENTER);
        mostrarAcceso();
    }

    private void cambiar(JPanel nuevo) {
        contenido.removeAll();
        contenido.add(nuevo, BorderLayout.CENTER);
        contenido.revalidate();
        contenido.repaint();
    }

    // ------------------------------------------------------------ iniciar sesión
    private void mostrarAcceso() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(alinear(Ui.tituloSerif("Bienvenida de nuevo", 24f)));
        p.add(Ui.espacioV(4));
        p.add(alinear(Ui.etiqueta("Ingresa para hacer tu pedido", Tema.sans(Font.PLAIN, 13f), Tema.GRIS)));
        p.add(Ui.espacioV(20));

        CampoTexto correo = new CampoTexto("tucorreo@ejemplo.com", null, 12);
        CampoClave clave = new CampoClave("Tu contraseña", 12);
        p.add(Formularios.campo("Correo electrónico", correo));
        p.add(Ui.espacioV(12));
        p.add(Formularios.campo("Contraseña", clave));
        p.add(Ui.espacioV(22));

        BotonRedondeado entrar = new BotonRedondeado("Iniciar sesión", 12).conRelleno(20, 13);
        entrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        entrar.setAlignmentX(LEFT_ALIGNMENT);
        Runnable accion = () -> {
            try {
                sesionController.iniciarSesion(correo.getText(), new String(clave.getPassword()));
                dispose();
                Aviso.mostrar(ventana, "¡Hola, " + sesionController.usuarioActual().getPrimerNombre() + "!");
            } catch (RuntimeException ex) {
                ventana.mostrarError(ex);
            }
        };
        entrar.addActionListener(e -> accion.run());
        clave.addActionListener(e -> accion.run());
        p.add(entrar);
        p.add(Ui.espacioV(16));

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        pie.setOpaque(false);
        pie.setAlignmentX(LEFT_ALIGNMENT);
        pie.add(Ui.etiqueta("¿Aún no tienes cuenta?", Tema.sans(Font.PLAIN, 13f), Tema.GRIS));
        pie.add(Ui.enlace("Regístrate", this::mostrarRegistro));
        p.add(pie);
        cambiar(p);
    }

    // ------------------------------------------------------------ registro
    private void mostrarRegistro() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(alinear(Ui.tituloSerif("Crea tu cuenta", 24f)));
        p.add(Ui.espacioV(14));

        CampoTexto nombre = new CampoTexto("Nombre y apellido", null, 12);
        CampoTexto correo = new CampoTexto("tucorreo@ejemplo.com", null, 12);
        CampoTexto telefono = new CampoTexto("999 999 999", null, 12);
        CampoClave clave = new CampoClave("Mínimo 6 caracteres", 12);
        CampoClave repetir = new CampoClave("Repite la contraseña", 12);
        p.add(Formularios.campo("Nombre completo", nombre));
        p.add(Ui.espacioV(8));
        p.add(Formularios.campo("Correo electrónico", correo));
        p.add(Ui.espacioV(8));
        p.add(Formularios.campo("Teléfono", telefono));
        p.add(Ui.espacioV(8));
        p.add(Formularios.campo("Contraseña", clave));
        p.add(Ui.espacioV(8));
        p.add(Formularios.campo("Repetir contraseña", repetir));
        p.add(Ui.espacioV(16));

        BotonRedondeado crear = new BotonRedondeado("Crear cuenta", 12).conRelleno(20, 13);
        crear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        crear.setAlignmentX(LEFT_ALIGNMENT);
        crear.addActionListener(e -> {
            try {
                String c1 = new String(clave.getPassword());
                if (!c1.equals(new String(repetir.getPassword()))) {
                    throw new com.florencia.util.NegocioException("Las contraseñas no coinciden.");
                }
                sesionController.registrar(nombre.getText(), correo.getText(), telefono.getText(), c1);
                dispose();
                Aviso.mostrar(ventana, "¡Cuenta creada! Bienvenida, " + sesionController.usuarioActual().getPrimerNombre());
            } catch (RuntimeException ex) {
                ventana.mostrarError(ex);
            }
        });
        p.add(crear);
        p.add(Ui.espacioV(12));
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        pie.setOpaque(false);
        pie.setAlignmentX(LEFT_ALIGNMENT);
        pie.add(Ui.etiqueta("¿Ya tienes cuenta?", Tema.sans(Font.PLAIN, 13f), Tema.GRIS));
        pie.add(Ui.enlace("Inicia sesión", this::mostrarAcceso));
        p.add(pie);
        cambiar(p);
    }

    private JLabel alinear(JLabel l) {
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
}
