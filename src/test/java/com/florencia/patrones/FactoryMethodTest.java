package com.florencia.patrones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.florencia.fabrica.ProductoCreator;
import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.Paleta;
import com.florencia.modelo.Producto;
import com.florencia.modelo.TipoProducto;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FactoryMethodTest {

    private DatosProducto datos(TipoProducto tipo) {
        DatosProducto d = new DatosProducto();
        d.nombre = "Producto " + tipo;
        d.descripcion = "x";
        d.precio = new BigDecimal("50.00");
        d.stock = 3;
        d.tipo = tipo;
        d.paleta = Paleta.MIXTO;
        return d;
    }

    @Test
    void cadaTipoCreaSuClaseConcreta() {
        for (TipoProducto tipo : TipoProducto.values()) {
            Producto p = ProductoCreator.de(tipo).crear(datos(tipo));
            assertEquals(tipo, p.getTipo());
        }
    }

    @Test
    void rechazaPrecioInvalido() {
        DatosProducto d = datos(TipoProducto.RAMO);
        d.precio = BigDecimal.ZERO;
        assertThrows(IllegalArgumentException.class, () -> ProductoCreator.de(TipoProducto.RAMO).crear(d));
    }

    @Test
    void rechazaStockNegativo() {
        DatosProducto d = datos(TipoProducto.CAJA);
        d.stock = -1;
        assertThrows(IllegalArgumentException.class, () -> ProductoCreator.de(TipoProducto.CAJA).crear(d));
    }
}
