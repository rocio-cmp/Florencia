package com.florencia.ui;

import com.florencia.controlador.UsuarioController;
import com.florencia.modelo.Rol;
import com.florencia.modelo.Usuario;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Administración de usuarios: el administrador crea cuentas (cliente o admin) y cambia roles. */
public class UsuariosAdminPanel extends JPanel {

    private final MainFrame ventana;
    private final UsuarioController usuarioController;
    private List<Usuario> usuarios = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Nombre", "Correo", "Teléfono", "Rol"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    private final CampoTexto nombre = new CampoTexto("Nombre y apellido", null, 10);
    private final CampoTexto correo = new CampoTexto("correo@ejemplo.com", null, 10);
    private final CampoTexto telefono = new CampoTexto("999 999 999", null, 10);
    private final CampoClave clave = new CampoClave("Mínimo 6 caracteres", 10);
    private final JComboBox<Rol> rol = new JComboBox<>(Rol.values());

    public UsuariosAdminPanel(MainFrame ventana, UsuarioController usuarioController) {
        this.ventana = ventana;
        this.usuarioController = usuarioController;
        setLayout(new BorderLayout(20, 0));
        setBackground(Tema.BLANCO);
        setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 30));

        Ui.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        sp.getViewport().setBackground(Tema.BLANCO);
        add(sp, BorderLayout.CENTER);
        add(construirFormulario(), BorderLayout.EAST);
        cargar();
    }

    private JPanel construirFormulario() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(340, 500));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Ui.titulo("Nuevo usuario", 17f));
        p.add(Ui.espacioV(10));
        p.add(Formularios.campo("Nombre completo", nombre));
        p.add(Ui.espacioV(6));
        p.add(Formularios.campo("Correo electrónico", correo));
        p.add(Ui.espacioV(6));
        p.add(Formularios.campo("Teléfono", telefono));
        p.add(Ui.espacioV(6));
        p.add(Formularios.campo("Contraseña inicial", clave));
        p.add(Ui.espacioV(6));
        p.add(Formularios.campo("Rol", rol));
        p.add(Ui.espacioV(14));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(LEFT_ALIGNMENT);
        BotonRedondeado crear = new BotonRedondeado("Crear usuario", 10).conRelleno(18, 10);
        BotonRedondeado cambiar = new BotonRedondeado("Cambiar rol", 10).secundario().conRelleno(16, 10);
        crear.addActionListener(e -> crear());
        cambiar.addActionListener(e -> cambiarRol());
        botones.add(crear);
        botones.add(cambiar);
        p.add(botones);
        p.add(Ui.espacioV(10));
        p.add(Ui.etiqueta("<html>Para cambiar el rol, selecciona un usuario de la<br>tabla, elige el rol y pulsa «Cambiar rol».</html>",
                Tema.sans(Font.PLAIN, 11.5f), Tema.GRIS));
        return p;
    }

    private void cargar() {
        try {
            usuarios = usuarioController.listar();
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
            return;
        }
        modelo.setRowCount(0);
        for (Usuario u : usuarios) {
            modelo.addRow(new Object[]{u.getId(), u.getNombre(), u.getEmail(), u.getTelefono(), u.getRol()});
        }
    }

    private void crear() {
        try {
            usuarioController.crear(nombre.getText(), correo.getText(), telefono.getText(),
                    new String(clave.getPassword()), (Rol) rol.getSelectedItem());
            Aviso.mostrar(ventana, "Usuario creado");
            nombre.setText("");
            correo.setText("");
            telefono.setText("");
            clave.setText("");
            cargar();
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
        }
    }

    private void cambiarRol() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= usuarios.size()) {
            ventana.mostrarError(new com.florencia.util.NegocioException("Selecciona un usuario de la tabla."));
            return;
        }
        try {
            usuarioController.cambiarRol(usuarios.get(fila), (Rol) rol.getSelectedItem());
            Aviso.mostrar(ventana, "Rol actualizado");
            cargar();
        } catch (RuntimeException ex) {
            ventana.mostrarError(ex);
        }
    }
}
