# FLORENCIA - FLORERÍA EN LÍNEA

## 1. Descripción del proyecto

Florencia es una aplicación de escritorio desarrollada en Java para la gestión de una florería en línea. El sistema permite a los clientes explorar un catálogo de productos florales, personalizar sus compras mediante productos adicionales, gestionar sus favoritos y realizar pedidos.

Asimismo, cuenta con un módulo administrativo que permite gestionar los productos, usuarios y pedidos registrados en el sistema.

El proyecto utiliza una interfaz gráfica desarrollada con Java Swing y una base de datos MySQL para almacenar y administrar la información. Su desarrollo está orientado a la aplicación de programación orientada a objetos y patrones de diseño, buscando una arquitectura organizada, modular y fácil de mantener.

## 2. Funcionalidades del sistema

### Módulo de clientes

- Registro de nuevos usuarios e inicio de sesión.
- Visualización del catálogo de productos florales.
- Exploración de productos por categorías.
- Búsqueda de productos.
- Visualización de productos populares.
- Personalización de productos mediante extras.
- Gestión del carrito de compras.
- Administración de productos favoritos.
- Aplicación de cupones de descuento.
- Registro y confirmación de pedidos.
- Selección de fecha y datos de entrega.
- Selección del método de pago.
- Consulta de pedidos realizados y sus respectivos estados.
- Suscripción para recibir novedades.

### Módulo administrativo

- Inicio de sesión con rol de administrador.
- Visualización y gestión de productos.
- Registro y edición de productos.
- Activación y desactivación de productos.
- Administración de usuarios.
- Creación de usuarios desde el módulo administrativo.
- Modificación de roles de usuarios.
- Visualización de pedidos registrados.
- Seguimiento y actualización de los estados de los pedidos.

## 3. Tecnologías utilizadas

| Tecnología | Descripción |
|---|---|
| Java 11 | Lenguaje de programación principal. |
| Java Swing | Desarrollo de la interfaz gráfica. |
| MySQL 8.x | Sistema de gestión de base de datos. |
| JDBC | Conexión entre Java y MySQL. |
| MySQL Connector/J 8.4.0 | Controlador de conexión a MySQL. |
| Apache Maven | Administración de dependencias y construcción del proyecto. |
| JUnit 5 | Implementación de pruebas automatizadas. |
| NetBeans IDE | Entorno de desarrollo utilizado. |

## 4. Requisitos del sistema

Para ejecutar correctamente el proyecto se requiere:

- JDK 11 o superior.
- Apache Maven.
- MySQL Server 8.x.
- MySQL Workbench (recomendado).
- NetBeans IDE o un entorno de desarrollo compatible con proyectos Maven.

## 5. Instalación y configuración

### 5.1. Clonar el repositorio

Clonar el repositorio desde GitHub utilizando el siguiente comando:

```bash
git clone https://github.com/rocio-cmp/Florencia
```

Ingresar a la carpeta del proyecto:

```bash
cd Florencia-main
```

### 5.2. Configuración de la base de datos

1. Iniciar el servidor MySQL.
2. Abrir MySQL Workbench.
3. Ubicar el archivo `database/florencia_db.sql`.
4. Abrir el archivo desde MySQL Workbench.
5. Ejecutar el script completo.

El script se encarga de crear la base de datos `florencia_db`, sus respectivas tablas y los registros iniciales necesarios para el funcionamiento de la aplicación.

**Importante:** el script elimina una base de datos existente con el mismo nombre antes de crearla nuevamente. Se recomienda realizar una copia de seguridad si se desea conservar información previa.

### 5.3. Configuración de la conexión

La aplicación utiliza el archivo `config.properties` para establecer la conexión con MySQL.

Ubicación:

```text
src/main/resources/config.properties
```

Contenido de ejemplo:

```properties
db.url=jdbc:mysql://localhost:3307/florencia_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima&characterEncoding=UTF-8
db.user=root
db.password=TU_CONTRASEÑA
```

Consideraciones:

- El puerto configurado inicialmente es `3307`.
- Si MySQL utiliza otro puerto, modificar la URL de conexión.
- Reemplazar el usuario y la contraseña según la configuración local.
- No compartir credenciales personales ni contraseñas reales en GitHub.

### 5.4. Abrir el proyecto en NetBeans

1. Abrir NetBeans IDE.
2. Seleccionar **File → Open Project**.
3. Buscar la carpeta `Florencia-main`.
4. Seleccionar el proyecto que contiene el archivo `pom.xml`.
5. Esperar a que Maven descargue las dependencias.
6. Verificar la configuración de la conexión a MySQL.
7. Ejecutar la clase principal `Main.java`.

Ubicación de la clase principal:

```text
src/main/java/com/florencia/Main.java
```

### 5.5. Ejecución mediante Maven

Desde la terminal, ubicarse en la carpeta principal del proyecto.

Para compilar:

```bash
mvn clean compile
```

Para ejecutar las pruebas:

```bash
mvn test
```

Para generar el archivo JAR:

```bash
mvn package
```

El archivo JAR y las dependencias necesarias se generan dentro de la carpeta `target`.

Para ejecutar el JAR generado:

```bash
java -jar target/Florencia-1.0.jar
```

## 6. Base de datos

El proyecto utiliza MySQL y cuenta con una base de datos denominada `florencia_db`.

Entre sus principales tablas se encuentran:

| Tabla | Descripción |
|---|---|
| categoria | Almacena las categorías de los productos. |
| producto | Registra los productos disponibles, sus precios y stock. |
| usuario | Almacena los datos de los usuarios y sus roles. |
| cupon | Gestiona los cupones de descuento. |
| suscriptor | Registra los correos de los suscriptores. |
| favorito | Almacena los productos favoritos de cada usuario. |
| pedido | Registra los pedidos realizados. |
| detalle_pedido | Almacena los productos incluidos en cada pedido. |
| detalle_extra | Registra los extras seleccionados para los productos. |
| historial_pedido | Registra los cambios de estado de los pedidos. |

La base de datos también utiliza tablas de referencia para los tipos de productos, paletas, roles, estados de pedidos, métodos de pago y tipos de extras.

## 7. Patrones de diseño implementados

El proyecto aplica seis patrones de diseño, distribuidos según las responsabilidades de cada componente.

| Patrón | Tipo | Implementación |
|---|---|---|
| Singleton | Creacional | `DatabaseConnection` administra una instancia centralizada de conexión a MySQL. |
| Factory Method | Creacional | `ProductoCreator` y sus creadores especializados permiten construir diferentes tipos de productos florales. |
| Decorator | Estructural | Permite agregar características y extras a los productos, como envoltorios premium, chocolates, peluches y tarjetas de dedicatoria. |
| Facade | Estructural | `FloreriaFacade` centraliza el acceso a las principales funcionalidades y servicios del sistema. |
| State | Comportamiento | Gestiona los diferentes estados de los pedidos mediante clases especializadas. |
| Observer | Comportamiento | Permite notificar eventos relacionados con los pedidos, actualizar el stock y registrar cambios en la bitácora. |

## 8. Principios SOLID aplicados

El desarrollo de Florencia aplica los cinco principios SOLID de la programación orientada a objetos, con el propósito de mejorar la organización del código, reducir el acoplamiento, facilitar el mantenimiento y permitir futuras ampliaciones del sistema.

### 8.1. Principio de responsabilidad única (SRP - Single Responsibility Principle)

Este principio establece que una clase debe tener una única responsabilidad principal, evitando que concentre diferentes tareas que deberían estar separadas.

**Aplicación en Florencia:**

Se observa en la separación de responsabilidades entre `PedidoService`, `CalculadorPrecioPedido` y `ValidadorEntrega`.

- `PedidoService`: administra el proceso de creación, consulta y actualización de pedidos.
- `CalculadorPrecioPedido`: calcula subtotales, descuentos y costos de envío.
- `ValidadorEntrega`: valida los datos necesarios para realizar una entrega.

**Ejemplo de código:**

```java
public class PedidoService {

    private final CalculadorPrecioPedido calculadorPrecio;
    private final ValidadorEntrega validadorEntrega;

    public PedidoService(
        PedidoRepository pedidos,
        ProductoRepository productos,
        CalculadorPrecioPedido calculadorPrecio,
        ValidadorEntrega validadorEntrega
    ) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.calculadorPrecio = calculadorPrecio;
        this.validadorEntrega = validadorEntrega;
    }
}
```

De esta manera, el cálculo de precios y la validación de entregas no se concentran dentro de una sola clase, sino que se delegan a componentes especializados.

### 8.2. Principio abierto/cerrado (OCP - Open/Closed Principle)

Este principio establece que las clases deben estar abiertas para la extensión, pero cerradas para la modificación. Esto significa que se deben poder agregar nuevas funcionalidades sin modificar constantemente el código existente.

**Aplicación en Florencia:**

Se implementa mediante el patrón Decorator, utilizando la interfaz `ItemVendible` y la clase abstracta `ExtraDecorator`.

Esto permite incorporar nuevos extras a los productos florales sin modificar la clase original `Producto`.

**Ejemplo de código:**

```java
public abstract class ExtraDecorator implements ItemVendible {

    protected final ItemVendible envuelto;
    private final ExtraTipo tipo;

    protected ExtraDecorator(
        ItemVendible envuelto,
        ExtraTipo tipo
    ) {
        this.envuelto = envuelto;
        this.tipo = tipo;
    }

    @Override
    public BigDecimal getPrecio() {
        return envuelto.getPrecio().add(tipo.getPrecio());
    }
}
```

Gracias a esta estructura, se pueden incorporar nuevos complementos, como chocolates, peluches, tarjetas o envoltorios especiales, sin modificar la implementación original del producto.

### 8.3. Principio de sustitución de Liskov (LSP - Liskov Substitution Principle)

Este principio establece que los objetos de una clase deben poder ser reemplazados por objetos de sus subclases sin alterar el funcionamiento esperado del programa.

**Aplicación en Florencia:**

Se utiliza la interfaz `ItemVendible`, que permite trabajar de manera uniforme con productos simples y productos personalizados mediante decoradores.

Tanto `Producto` como los decoradores pueden utilizarse mediante esta misma abstracción.

**Ejemplo de código:**

```java
public interface ItemVendible {

    String getDescripcion();

    BigDecimal getPrecio();

    Producto getProductoBase();

    List<String> getCodigosExtras();
}
```

La clase `ExtraDecorator` implementa esta interfaz y mantiene el comportamiento esperado de un elemento vendible.

```java
@Override
public BigDecimal getPrecio() {
    return envuelto.getPrecio().add(tipo.getPrecio());
}
```

Así, el sistema puede trabajar con un producto normal o uno que tenga extras agregados sin necesitar una lógica diferente para cada caso.

### 8.4. Principio de segregación de interfaces (ISP - Interface Segregation Principle)

Este principio establece que una clase no debe estar obligada a implementar métodos que no necesita. Para ello, se recomienda dividir las interfaces grandes en interfaces más específicas según las responsabilidades de cada componente.

**Aplicación en Florencia:**

El proyecto organiza las operaciones mediante interfaces independientes dentro del paquete `puerto`.

Algunos ejemplos son:

- `CarritoOperations`: operaciones relacionadas con el carrito y la compra.
- `CatalogoOperations`: operaciones relacionadas con la consulta del catálogo.
- `PedidoOperations`: operaciones de consulta y gestión de pedidos.
- `ProductoAdminOperations`: operaciones administrativas de productos.
- `SesionOperations`: operaciones relacionadas con la sesión.
- `UsuarioAdminOperations`: operaciones administrativas de usuarios.

**Ejemplo de código:**

```java
public interface PedidoOperations {

    List<Pedido> misPedidos();

    List<Pedido> todosLosPedidos();

    void cargarDetalle(Pedido pedido);

    void avanzarPedido(Pedido pedido);

    void cancelarPedido(Pedido pedido);
}
```

Esta separación permite que cada controlador dependa únicamente de las operaciones correspondientes a su funcionalidad, evitando interfaces demasiado generales.

### 8.5. Principio de inversión de dependencias (DIP - Dependency Inversion Principle)

Este principio establece que los componentes de alto nivel no deben depender directamente de implementaciones concretas, sino de abstracciones. De esta manera, se reduce el acoplamiento y se facilita el reemplazo de implementaciones.

**Aplicación en Florencia:**

Se aplica mediante interfaces de repositorio y de operaciones, que permiten separar la lógica del negocio de los detalles de implementación.

Por ejemplo, `PedidoController` recibe una dependencia de tipo `PedidoOperations` en lugar de depender directamente de una clase concreta.

**Ejemplo de código:**

```java
public class PedidoController {

    private final PedidoOperations fachada;

    public PedidoController(PedidoOperations fachada) {
        if (fachada == null) {
            throw new IllegalArgumentException(
                "La dependencia es obligatoria."
            );
        }

        this.fachada = fachada;
    }
}
```

Asimismo, `PedidoService` recibe repositorios mediante sus respectivas interfaces:

```java
public PedidoService(
    PedidoRepository pedidos,
    ProductoRepository productos,
    CalculadorPrecioPedido calculadorPrecio,
    ValidadorEntrega validadorEntrega
) {
    this.pedidos = pedidos;
    this.productos = productos;
    this.calculadorPrecio = calculadorPrecio;
    this.validadorEntrega = validadorEntrega;
}
```

Esto permite utilizar diferentes implementaciones de los repositorios, como las que trabajan con MySQL y las utilizadas en las pruebas en memoria, sin cambiar la lógica principal del servicio.

### Resumen de los principios SOLID

| Principio | Aplicación en Florencia | Clases o interfaces relacionadas |
|---|---|---|
| SRP | Separación de responsabilidades. | `PedidoService`, `CalculadorPrecioPedido`, `ValidadorEntrega`. |
| OCP | Extensión de productos mediante decoradores. | `ItemVendible`, `ExtraDecorator`. |
| LSP | Sustitución de productos simples por productos personalizados. | `ItemVendible`, `Producto`, `ExtraDecorator`. |
| ISP | Interfaces específicas según cada funcionalidad. | Interfaces del paquete `puerto`. |
| DIP | Dependencia de abstracciones en lugar de implementaciones concretas. | `PedidoController`, `PedidoOperations`, `PedidoService`, `PedidoRepository`. |

La aplicación de estos cinco principios contribuye a que Florencia tenga una estructura modular, flexible y mantenible, facilitando la incorporación de nuevas funcionalidades sin afectar innecesariamente los componentes existentes.

## 9. Estructura del proyecto

```text
Florencia-main/
│
├── database/
│   └── florencia_db.sql
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/florencia/
│   │   │       ├── config/
│   │   │       ├── controlador/
│   │   │       ├── dao/
│   │   │       ├── decorador/
│   │   │       ├── estado/
│   │   │       ├── fabrica/
│   │   │       ├── fachada/
│   │   │       ├── modelo/
│   │   │       ├── observador/
│   │   │       ├── puerto/
│   │   │       ├── repositorio/
│   │   │       ├── servicio/
│   │   │       ├── ui/
│   │   │       ├── util/
│   │   │       └── Main.java
│   │   │
│   │   └── resources/
│   │
│   └── test/
│       └── java/
│           └── com/florencia/
│               ├── memoria/
│               ├── patrones/
│               └── servicio/
│
├── .gitignore
└── pom.xml
```

### Descripción de los paquetes

- **config:** configuración de la aplicación, conexión a MySQL y gestión de sesiones.
- **controlador:** coordina las acciones de la interfaz gráfica con la lógica del sistema.
- **dao:** contiene las implementaciones de acceso a la base de datos.
- **decorador:** implementa la personalización de productos mediante extras.
- **estado:** administra los estados de los pedidos.
- **fabrica:** contiene las clases encargadas de crear los diferentes tipos de productos.
- **fachada:** proporciona un acceso centralizado a las funcionalidades principales.
- **modelo:** contiene las entidades y clases que representan los elementos del negocio.
- **observador:** gestiona las notificaciones y eventos relacionados con los pedidos.
- **puerto:** define las interfaces de las operaciones del sistema.
- **repositorio:** establece los contratos para el acceso y gestión de los datos.
- **servicio:** contiene las reglas y lógica del negocio.
- **ui:** contiene las ventanas, paneles y componentes gráficos.
- **util:** contiene clases auxiliares y manejo de excepciones.

## 10. Pruebas automatizadas

El proyecto incorpora pruebas automatizadas utilizando JUnit 5.

Las pruebas se encuentran organizadas en los siguientes paquetes:

- `memoria`: implementación de repositorios en memoria para las pruebas.
- `patrones`: pruebas de los patrones Singleton, Factory Method, Decorator y State.
- `servicio`: pruebas de los procesos relacionados con la gestión de pedidos.

Para ejecutar todas las pruebas:

```bash
mvn test
```

## 11. Consideraciones importantes

- Es necesario iniciar MySQL antes de ejecutar la aplicación.
- La base de datos debe estar creada y contener los registros iniciales.
- La conexión debe estar correctamente configurada en `config.properties`.
- Los datos de conexión deben adaptarse al entorno de cada usuario.
- El procesamiento del pago se encuentra simulado dentro de la aplicación; no representa una integración con una pasarela de pago real.

## 12. Información del proyecto

**Nombre del proyecto:** Florencia - Florería en línea.

**Tipo de aplicación:** Aplicación de escritorio.

**Lenguaje de programación:** Java.

**Base de datos:** MySQL.

**Interfaz gráfica:** Java Swing.

**Gestión de dependencias:** Apache Maven.

**Propósito académico:** Aplicación de programación orientada a objetos, conexión a bases de datos y patrones de diseño para el desarrollo de un sistema de gestión de una florería.

---

**FLORENCIA - FLORERÍA EN LÍNEA**

Proyecto académico desarrollado en Java.
