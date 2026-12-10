package com.florencia.memoria;

import com.florencia.estado.EstadoPedidoFactory;
import com.florencia.fabrica.ProductoCreator;
import com.florencia.modelo.Categoria;
import com.florencia.modelo.Cupon;
import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.Paleta;
import com.florencia.modelo.Pedido;
import com.florencia.modelo.Producto;
import com.florencia.modelo.Rol;
import com.florencia.modelo.TipoProducto;
import com.florencia.modelo.Usuario;
import com.florencia.repositorio.CategoriaRepository;
import com.florencia.repositorio.CuponRepository;
import com.florencia.repositorio.FabricaRepositorios;
import com.florencia.repositorio.FavoritoRepository;
import com.florencia.repositorio.PedidoRepository;
import com.florencia.repositorio.ProductoRepository;
import com.florencia.repositorio.SuscriptorRepository;
import com.florencia.repositorio.UsuarioRepository;
import com.florencia.util.Formato;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Abstract Factory alternativa: repositorios en memoria con los mismos datos del script SQL.
 * Sirve para probar la interfaz sin MySQL (demuestra la inversión de dependencias).
 */
public class FabricaRepositoriosMemoria implements FabricaRepositorios {

    private final List<Categoria> categorias = new ArrayList<>();
    private final List<Producto> productos = new ArrayList<>();
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();
    private final List<Cupon> cupones = new ArrayList<>();
    private final Set<String> favoritos = new HashSet<>();
    private final Set<String> suscriptores = new HashSet<>();

    public FabricaRepositoriosMemoria() {
        categorias.add(new Categoria(1, "Ramos", TipoProducto.RAMO, Paleta.ROSA));
        categorias.add(new Categoria(2, "Monoramos", TipoProducto.MONORAMO, Paleta.TULIPAN));
        categorias.add(new Categoria(3, "Flores en caja", TipoProducto.CAJA, Paleta.ROSA));
        categorias.add(new Categoria(4, "Composiciones", TipoProducto.COMPOSICION, Paleta.MIXTO));
        categorias.add(new Categoria(5, "Boda", TipoProducto.BODA, Paleta.BLANCO));
        categorias.add(new Categoria(6, "Regalos", TipoProducto.REGALO, Paleta.ROSA));

        p(1, "Ternura", "89.90", 25, TipoProducto.RAMO, Paleta.MIXTO, true);
        p(1, "Romance", "119.90", 20, TipoProducto.RAMO, Paleta.ROSA, true);
        p(1, "Blanca clásica", "99.90", 18, TipoProducto.RAMO, Paleta.BLANCO, true);
        p(1, "Peonías nube", "149.90", 12, TipoProducto.RAMO, Paleta.PEONIA, true);
        p(1, "Jardín de noche", "129.90", 15, TipoProducto.RAMO, Paleta.MIXTO, true);
        p(1, "Rojo pasión", "139.90", 22, TipoProducto.RAMO, Paleta.ROJO, false);
        p(2, "Tulipanes rosados", "79.90", 30, TipoProducto.MONORAMO, Paleta.TULIPAN, false);
        p(2, "Docena de rosas", "129.90", 24, TipoProducto.MONORAMO, Paleta.ROJO, false);
        p(3, "Caja Rosé", "159.90", 14, TipoProducto.CAJA, Paleta.ROSA, false);
        p(3, "Caja Blanca", "169.90", 10, TipoProducto.CAJA, Paleta.BLANCO, false);
        p(4, "Composición Primavera", "179.90", 9, TipoProducto.COMPOSICION, Paleta.MIXTO, false);
        p(5, "Bouquet novia clásico", "249.90", 6, TipoProducto.BODA, Paleta.BLANCO, false);
        p(6, "Set Amor con oso", "139.90", 12, TipoProducto.REGALO, Paleta.ROSA, false);

        usuario("Administrador Florencia", "admin@florencia.com", "999111222", "admin123", Rol.ADMIN);
        usuario("Cliente de Prueba", "cliente@florencia.com", "988777666", "cliente123", Rol.CLIENTE);
        Cupon c = new Cupon();
        c.setId(1);
        c.setCodigo("FLOR10");
        c.setPorcentaje(new BigDecimal("10"));
        c.setSoloPrimerPedido(true);
        c.setActivo(true);
        cupones.add(c);
    }

    private void p(int cat, String nombre, String precio, int stock, TipoProducto t, Paleta pal, boolean popular) {
        DatosProducto d = new DatosProducto();
        d.id = productos.size() + 1;
        d.categoriaId = cat;
        d.nombre = nombre;
        d.descripcion = "Descripción de " + nombre;
        d.precio = new BigDecimal(precio);
        d.stock = stock;
        d.tipo = t;
        d.paleta = pal;
        d.popular = popular;
        productos.add(ProductoCreator.de(t).crear(d));
    }

    private void usuario(String nombre, String email, String tel, String clave, Rol rol) {
        Usuario u = new Usuario();
        u.setId(usuarios.size() + 1);
        u.setNombre(nombre);
        u.setEmail(email);
        u.setTelefono(tel);
        u.setPasswordHash(Formato.sha256(clave));
        u.setRol(rol);
        usuarios.add(u);
    }

    @Override
    public CategoriaRepository categorias() {
        return new CategoriaRepository() {
            @Override public List<Categoria> listar() { return new ArrayList<>(categorias); }
            @Override public Categoria buscarPorId(int id) { return categorias.get(id - 1); }
        };
    }

    @Override
    public ProductoRepository productos() {
        return new ProductoRepository() {
            private List<Producto> filtrar(java.util.function.Predicate<Producto> f) {
                List<Producto> r = new ArrayList<>();
                for (Producto x : productos) {
                    if (f.test(x)) {
                        r.add(x);
                    }
                }
                return r;
            }
            @Override public List<Producto> listarActivos() { return filtrar(Producto::isActivo); }
            @Override public List<Producto> listarTodos() { return new ArrayList<>(productos); }
            @Override public List<Producto> listarPorCategoria(int id) { return filtrar(x -> x.isActivo() && x.getCategoriaId() == id); }
            @Override public List<Producto> listarPopulares(int n) {
                List<Producto> r = filtrar(x -> x.isActivo() && x.isPopular());
                return r.size() > n ? r.subList(0, n) : r;
            }
            @Override public List<Producto> buscar(String t) {
                String q = t.toLowerCase();
                return filtrar(x -> x.isActivo() && (x.getNombre().toLowerCase().contains(q) || x.getDetalle().toLowerCase().contains(q)));
            }
            @Override public Producto buscarPorId(int id) {
                for (Producto x : productos) {
                    if (x.getId() == id) {
                        return x;
                    }
                }
                return null;
            }
            @Override public Producto guardar(Producto x) {
                if (x.getId() == 0) {
                    x.setId(productos.size() + 1);
                    productos.add(x);
                } else {
                    productos.set(x.getId() - 1, x);
                }
                return x;
            }
            @Override public void eliminar(int id) { buscarPorId(id).setActivo(false); }
            @Override public void actualizarStock(int id, int delta) {
                Producto x = buscarPorId(id);
                x.setStock(x.getStock() + delta);
            }
        };
    }

    @Override
    public UsuarioRepository usuarios() {
        return new UsuarioRepository() {
            @Override public Usuario buscarPorEmail(String e) {
                for (Usuario u : usuarios) {
                    if (u.getEmail().equals(e)) {
                        return u;
                    }
                }
                return null;
            }
            @Override public Usuario guardar(Usuario u) {
                u.setId(usuarios.size() + 1);
                usuarios.add(u);
                return u;
            }
            @Override public List<Usuario> listarTodos() { return new ArrayList<>(usuarios); }
            @Override public void actualizarRol(int id, String rol) { usuarios.get(id - 1).setRol(Rol.valueOf(rol)); }
        };
    }

    @Override
    public PedidoRepository pedidos() {
        return new PedidoRepository() {
            @Override public Pedido guardar(Pedido p) {
                for (com.florencia.modelo.DetallePedido d : p.getDetalles()) {
                    Producto prod = productos().buscarPorId(d.getProductoId());
                    if (prod.getStock() < d.getCantidad()) {
                        throw new com.florencia.util.RepositorioException("Stock insuficiente para el producto #" + prod.getId() + ".", null);
                    }
                }
                for (com.florencia.modelo.DetallePedido d : p.getDetalles()) {
                    productos().actualizarStock(d.getProductoId(), -d.getCantidad());
                }
                p.setId(pedidos.size() + 1);
                pedidos.add(p);
                return p;
            }
            @Override public List<Pedido> listarPorUsuario(int id) {
                List<Pedido> r = new ArrayList<>();
                for (Pedido p : pedidos) {
                    if (p.getUsuarioId() == id) {
                        r.add(p);
                    }
                }
                return r;
            }
            @Override public List<Pedido> listarTodos() { return new ArrayList<>(pedidos); }
            @Override public void cargarDetalle(Pedido p) { }
            @Override public void actualizarEstado(int id, String codigo) {
                pedidos.get(id - 1).setEstado(EstadoPedidoFactory.desdeCodigo(codigo));
            }
            @Override public void registrarHistorial(int id, String estado, String nota) { }
            @Override public int contarPorUsuario(int id) { return listarPorUsuario(id).size(); }
        };
    }

    @Override
    public CuponRepository cupones() {
        return codigo -> {
            for (Cupon c : cupones) {
                if (c.getCodigo().equals(codigo)) {
                    return c;
                }
            }
            return null;
        };
    }

    @Override
    public FavoritoRepository favoritos() {
        return new FavoritoRepository() {
            @Override public Set<Integer> idsPorUsuario(int u) {
                Set<Integer> r = new HashSet<>();
                for (String k : favoritos) {
                    String[] a = k.split(":");
                    if (Integer.parseInt(a[0]) == u) {
                        r.add(Integer.parseInt(a[1]));
                    }
                }
                return r;
            }
            @Override public void agregar(int u, int p) { favoritos.add(u + ":" + p); }
            @Override public void quitar(int u, int p) { favoritos.remove(u + ":" + p); }
        };
    }

    @Override
    public SuscriptorRepository suscriptores() {
        return email -> suscriptores.add(email);
    }
}
