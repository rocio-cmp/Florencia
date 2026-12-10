package com.florencia.modelo;

public class Usuario {

    private int id;
    private String nombre;
    private String email;
    private String telefono;
    private String passwordHash;
    private Rol rol = Rol.CLIENTE;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public boolean esAdmin() {
        return rol == Rol.ADMIN;
    }

    public String getPrimerNombre() {
        String n = nombre == null ? "" : nombre.trim();
        int i = n.indexOf(' ');
        return i > 0 ? n.substring(0, i) : n;
    }
}
