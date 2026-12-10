package com.florencia.repositorio;

/**
 * Patrón ABSTRACT FACTORY (creacional): agrupa la creación de todos los repositorios.
 * La implementación MySQL se usa en producción; la de memoria, en las pruebas visuales.
 */
public interface FabricaRepositorios {

    CategoriaRepository categorias();

    ProductoRepository productos();

    UsuarioRepository usuarios();

    PedidoRepository pedidos();

    CuponRepository cupones();

    FavoritoRepository favoritos();

    SuscriptorRepository suscriptores();
}
