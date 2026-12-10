package com.florencia.repositorio;

import com.florencia.modelo.Categoria;
import java.util.List;

public interface CategoriaRepository {

    List<Categoria> listar();

    Categoria buscarPorId(int id);
}
