package com.florencia.dao;

import com.florencia.modelo.Cupon;
import com.florencia.repositorio.CuponRepository;
import com.florencia.util.RepositorioException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CuponDAO implements CuponRepository {

    @Override
    public Cupon buscarPorCodigo(String codigo) {
        String sql = "SELECT id, codigo, porcentaje, solo_primer_pedido, activo FROM cupon WHERE codigo = ?";
        try (PreparedStatement ps = JdbcUtil.con().prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Cupon c = new Cupon();
                c.setId(rs.getInt("id"));
                c.setCodigo(rs.getString("codigo"));
                c.setPorcentaje(rs.getBigDecimal("porcentaje"));
                c.setSoloPrimerPedido(rs.getBoolean("solo_primer_pedido"));
                c.setActivo(rs.getBoolean("activo"));
                return c;
            }
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo consultar el cupón", e);
        }
    }
}
