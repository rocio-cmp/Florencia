package com.florencia.patrones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.florencia.decorador.ExtraTipo;
import com.florencia.decorador.Extras;
import com.florencia.fabrica.ProductoCreator;
import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.ItemVendible;
import com.florencia.modelo.Paleta;
import com.florencia.modelo.Producto;
import com.florencia.modelo.TipoProducto;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class DecoratorTest {

    private Producto ramo() {
        DatosProducto d = new DatosProducto();
        d.id = 1;
        d.nombre = "Ternura";
        d.descripcion = "Ramo de prueba";
        d.precio = new BigDecimal("100.00");
        d.stock = 5;
        d.tipo = TipoProducto.RAMO;
        d.paleta = Paleta.ROSA;
        return ProductoCreator.de(TipoProducto.RAMO).crear(d);
    }

    @Test
    void sinExtrasDevuelveElMismoProducto() {
        Producto p = ramo();
        assertSame(p, Extras.aplicar(p, Collections.<ExtraTipo>emptyList()));
    }

    @Test
    void cadaExtraSumaSuPrecioYSuDescripcion() {
        Producto p = ramo();
        ItemVendible item = Extras.aplicar(p, Arrays.asList(ExtraTipo.TARJETA, ExtraTipo.PELUCHE));

        assertEquals(new BigDecimal("140.00"), item.getPrecio());          // 100 + 5 + 35
        assertEquals(Arrays.asList("TARJETA", "PELUCHE"), item.getCodigosExtras());
        assertSame(p, item.getProductoBase());
        assertEquals("Ternura + Tarjeta con dedicatoria + Osito de peluche", item.getDescripcion());
    }

    @Test
    void decorarNoModificaElPrecioDelProductoOriginal() {
        Producto p = ramo();
        Extras.aplicar(p, Arrays.asList(ExtraTipo.CHOCOLATES));
        assertEquals(new BigDecimal("100.00"), p.getPrecio());
    }
}
