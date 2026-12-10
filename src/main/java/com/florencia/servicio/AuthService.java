package com.florencia.servicio;

import com.florencia.config.Sesion;
import com.florencia.modelo.Rol;
import com.florencia.modelo.Usuario;
import com.florencia.repositorio.UsuarioRepository;
import com.florencia.util.Formato;
import com.florencia.util.NegocioException;
import java.util.List;

/** Responsabilidad única: autenticación, registro y administración de usuarios. */
public class AuthService {

    private final UsuarioRepository usuarios;

    public AuthService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public Usuario iniciarSesion(String email, String clave) {
        if (email == null || email.trim().isEmpty() || clave == null || clave.isEmpty()) {
            throw new NegocioException("Ingresa tu correo y tu contraseña.");
        }
        Usuario u = usuarios.buscarPorEmail(email.trim().toLowerCase());
        if (u == null || !u.getPasswordHash().equals(Formato.sha256(clave))) {
            throw new NegocioException("Correo o contraseña incorrectos.");
        }
        Sesion.getInstancia().setUsuario(u);
        return u;
    }

    /** Registro público: crea un CLIENTE y abre sesión. */
    public Usuario registrar(String nombre, String email, String telefono, String clave) {
        Usuario u = crear(nombre, email, telefono, clave, Rol.CLIENTE);
        Sesion.getInstancia().setUsuario(u);
        return u;
    }

    /** Alta hecha por un administrador (puede elegir el rol); no cambia la sesión. */
    public Usuario crearPorAdmin(String nombre, String email, String telefono, String clave, Rol rol) {
        exigirAdmin();
        return crear(nombre, email, telefono, clave, rol);
    }

    public List<Usuario> listar() {
        exigirAdmin();
        return usuarios.listarTodos();
    }

    public void cambiarRol(Usuario objetivo, Rol nuevo) {
        exigirAdmin();
        Usuario actual = Sesion.getInstancia().getUsuario();
        if (actual.getId() == objetivo.getId()) {
            throw new NegocioException("No puedes cambiar tu propio rol.");
        }
        usuarios.actualizarRol(objetivo.getId(), nuevo.name());
        objetivo.setRol(nuevo);
    }

    private void exigirAdmin() {
        if (!Sesion.getInstancia().esAdmin()) {
            throw new NegocioException("Solo un administrador puede gestionar usuarios.");
        }
    }

    private Usuario crear(String nombre, String email, String telefono, String clave, Rol rol) {
        if (nombre == null || nombre.trim().length() < 3) {
            throw new NegocioException("Escribe el nombre completo.");
        }
        if (!Formato.emailValido(email)) {
            throw new NegocioException("El correo no tiene un formato válido.");
        }
        if (clave == null || clave.length() < 6) {
            throw new NegocioException("La contraseña debe tener al menos 6 caracteres.");
        }
        if (telefono != null && !telefono.trim().isEmpty() && !telefono.trim().matches("[0-9+ ]{7,15}")) {
            throw new NegocioException("El teléfono solo puede tener números (7 a 15 dígitos).");
        }
        String correo = email.trim().toLowerCase();
        if (usuarios.buscarPorEmail(correo) != null) {
            throw new NegocioException("Ya existe una cuenta con ese correo.");
        }
        Usuario u = new Usuario();
        u.setNombre(nombre.trim());
        u.setEmail(correo);
        u.setTelefono(telefono == null ? "" : telefono.trim());
        u.setPasswordHash(Formato.sha256(clave));
        u.setRol(rol);
        return usuarios.guardar(u);
    }

    public void cerrarSesion() {
        Sesion.getInstancia().cerrar();
    }
}
