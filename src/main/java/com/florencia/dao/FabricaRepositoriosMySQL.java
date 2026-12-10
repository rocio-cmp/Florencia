package com.florencia.dao;

import com.florencia.repositorio.CategoriaRepository;
import com.florencia.repositorio.CuponRepository;
import com.florencia.repositorio.FabricaRepositorios;
import com.florencia.repositorio.FavoritoRepository;
import com.florencia.repositorio.PedidoRepository;
import com.florencia.repositorio.ProductoRepository;
import com.florencia.repositorio.SuscriptorRepository;
import com.florencia.repositorio.UsuarioRepository;

/** Abstract Factory concreta: crea los repositorios que usan MySQL. */
public class FabricaRepositoriosMySQL implements FabricaRepositorios {

    @Override public CategoriaRepository categorias() { return new CategoriaDAO(); }
    @Override public ProductoRepository productos() { return new ProductoDAO(); }
    @Override public UsuarioRepository usuarios() { return new UsuarioDAO(); }
    @Override public PedidoRepository pedidos() { return new PedidoDAO(); }
    @Override public CuponRepository cupones() { return new CuponDAO(); }
    @Override public FavoritoRepository favoritos() { return new FavoritoDAO(); }
    @Override public SuscriptorRepository suscriptores() { return new SuscriptorDAO(); }
}
