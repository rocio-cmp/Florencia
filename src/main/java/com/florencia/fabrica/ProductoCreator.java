package com.florencia.fabrica;

import com.florencia.modelo.DatosProducto;
import com.florencia.modelo.Producto;
import com.florencia.modelo.TipoProducto;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Patrón FACTORY METHOD (creacional).
 * El método {@link #crearProducto()} lo implementa cada creador concreto;
 * {@link #crear(DatosProducto)} es el método plantilla que valida y rellena el objeto.
 * Agregar un tipo nuevo = agregar un creador, sin tocar el código existente (Open/Closed).
 */
public abstract class ProductoCreator {

    /** Método fábrica: cada subclase decide qué clase concreta instanciar. */
    protected abstract Producto crearProducto();

    public final Producto crear(DatosProducto datos) {
        if (datos.nombre == null || datos.nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (datos.precio == null || datos.precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
        if (datos.stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        Producto producto = crearProducto();
        producto.cargar(datos);
        return producto;
    }

    /** Selecciona el creador adecuado para cada tipo. */
    public static ProductoCreator de(TipoProducto tipo) {
        Supplier<ProductoCreator> creador = CREADORES.get(tipo);
        if (creador == null) {
            throw new IllegalArgumentException("No hay creador registrado para el tipo " + tipo);
        }
        return creador.get();
    }

    /** Tabla de creadores: agregar un tipo nuevo es una línea aquí, sin ramas condicionales. */
    private static final Map<TipoProducto, Supplier<ProductoCreator>> CREADORES = new EnumMap<>(TipoProducto.class);
    static {
        CREADORES.put(TipoProducto.RAMO, RamoCreator::new);
        CREADORES.put(TipoProducto.MONORAMO, MonoramoCreator::new);
        CREADORES.put(TipoProducto.CAJA, CajaFloresCreator::new);
        CREADORES.put(TipoProducto.COMPOSICION, ComposicionCreator::new);
        CREADORES.put(TipoProducto.BODA, ArregloBodaCreator::new);
        CREADORES.put(TipoProducto.REGALO, RegaloCreator::new);
    }
}
