package com.florencia.repositorio;

import com.florencia.modelo.Cupon;

public interface CuponRepository {

    Cupon buscarPorCodigo(String codigo);
}
