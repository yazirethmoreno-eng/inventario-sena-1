# Sistema de Gestión de Inventario – Módulo de productos

Evidencias **GA7-220501096-AA3-EV01** (Codificación de módulos del software stand-alone, web y móvil) y
**GA7-220501096-AA3-EV02** (Módulos de software stand-alone, web y móvil codificados y probados).

**Aprendiz:** Yazireth Llerena · **Programa:** Análisis y Desarrollo de Software (228118) · **SENA**

## ¿Qué hace?

Módulo de gestión de productos de una tienda: registrar, consultar, buscar, editar y eliminar productos, con alerta de
stock bajo y valor total del inventario. Una sola base de código funciona en tres modalidades:

| Modalidad | Cómo se cumple |
|---|---|
| **Stand-alone** | Un solo archivo ejecutable (`java -jar inventario.jar`) con servidor Tomcat y base de datos H2 embebidos. No requiere instalar servidor ni motor de base de datos. |
| **Web** | Vistas HTML con Spring MVC + Thymeleaf en `http://localhost:8080`. |
| **Móvil** | Diseño adaptable (responsive) para celulares y API REST en JSON (`/api/productos`) para que la consuma una app móvil. |

## Tecnologías

Java 17 · Spring Boot 3.3 (framework de Java para desarrollo ágil) · Spring MVC · Spring Data JPA / Hibernate ·
Bean Validation · Thymeleaf · H2 (o MySQL) · JUnit 5 · Mockito · MockMvc · Maven · Git.

## Historias de usuario implementadas

| HU | Como... quiero... para... |
|---|---|
| HU-01 | Como administrador quiero **registrar productos** con validación de sus datos para tener el inventario actualizado y sin errores. |
| HU-02 | Como administrador quiero **consultar y buscar productos** por nombre, código o categoría para encontrarlos rápido. |
| HU-03 | Como administrador quiero **editar un producto** para corregir datos o actualizar existencias. |
| HU-04 | Como administrador quiero **eliminar un producto** con confirmación previa para no borrar por error. |
| HU-05 | Como administrador quiero ver una **alerta de stock bajo** (5 unidades o menos) y el valor del inventario para saber qué pedir. |
| HU-06 | Como usuario móvil quiero **usar el sistema desde el celular** (vista adaptable y API REST) para consultarlo desde cualquier lugar. |

## Estructura del proyecto (arquitectura por capas, MVC)

```
inventario/
├── pom.xml                         # Dependencias Maven
├── mvnw / mvnw.cmd                 # Maven Wrapper (no requiere instalar Maven)
└── src/
    ├── main/java/co/edu/sena/inventario/
    │   ├── InventarioApplication.java      # Clase principal
    │   ├── modelo/                         # Entidad Producto, enum Categoria, validación de fechas
    │   ├── repositorio/                    # Acceso a datos (Spring Data JPA)
    │   ├── servicio/                       # Lógica de negocio y excepciones
    │   ├── controlador/                    # Controladores web (vistas HTML)
    │   ├── api/                            # API REST para móvil y manejo de errores JSON
    │   └── config/                         # Datos de ejemplo
    ├── main/resources/
    │   ├── templates/                      # Vistas Thymeleaf
    │   ├── static/css/estilos.css          # Estilos responsive
    │   ├── static/js/validaciones.js       # Validaciones en el navegador
    │   ├── application.properties          # Configuración (H2)
    │   ├── application-mysql.properties    # Perfil opcional MySQL
    │   └── messages.properties             # Mensajes de error de conversión
    └── test/java/...                       # 62 pruebas automáticas
```

## Cómo ejecutar

Requisito: **Java 17 o superior** (`java -version`).

```bash
# Windows
mvnw.cmd spring-boot:run
# Linux / macOS
./mvnw spring-boot:run
```

Abrir `http://localhost:8080`. La primera vez se cargan 5 productos de ejemplo.

Para generar el ejecutable stand-alone:

```bash
mvnw.cmd clean package
java -jar target/inventario.jar
```

Para usar MySQL: crear la base `inventario`, ajustar usuario/clave en `application-mysql.properties` y ejecutar
`mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=mysql`.

Consola de base de datos H2: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./datos/inventario`, usuario `sa`, sin clave).

## API REST (móvil)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/productos?texto=&categoria=` | Listar / buscar | 200 |
| GET | `/api/productos/{id}` | Consultar uno | 200, 404 |
| GET | `/api/productos/stock-bajo` | Productos con stock bajo | 200 |
| POST | `/api/productos` | Registrar | 201, 400, 409 |
| PUT | `/api/productos/{id}` | Actualizar | 200, 400, 404, 409 |
| DELETE | `/api/productos/{id}` | Eliminar | 204, 404 |

Ejemplo:

```bash
curl -X POST http://localhost:8080/api/productos -H "Content-Type: application/json" \
  -d "{\"codigo\":\"TEC-0002\",\"nombre\":\"Teclado USB\",\"categoria\":\"TECNOLOGIA\",\"precio\":60000,\"cantidad\":7,\"fechaIngreso\":\"2026-11-28\"}"
```

## Validaciones

| Campo | Regla |
|---|---|
| Código | Obligatorio, formato `AAA-0000`, único. |
| Nombre | Obligatorio, 3 a 60 caracteres, solo letras (con tildes y ñ), números, espacio, punto, coma y guion. |
| Categoría | Obligatoria, de la lista. |
| Precio | Obligatorio, número mayor que 0, máximo 99.999.999,99, máximo 2 decimales. |
| Cantidad | Obligatoria, entero entre 0 y 10.000. |
| Fecha de ingreso | Obligatoria, no puede ser futura. |
| Fecha de vencimiento | Opcional, posterior a la fecha de ingreso. |
| Descripción | Opcional, máximo 255 caracteres. |

Las validaciones se aplican en **el navegador** (JavaScript, respuesta inmediata) y en **el servidor** (Bean Validation),
por lo que se cumplen aunque se desactive JavaScript o se use la API.

## Pruebas

```bash
mvnw.cmd test
```

62 pruebas automáticas (todas aprobadas):

| Clase de prueba | Tipo | Pruebas |
|---|---|---|
| `ProductoValidacionTest` | Unitarias de validación (textos, longitudes, caracteres especiales, números, fechas) | 35 |
| `ProductoServicioTest` | Unitarias de lógica de negocio con Mockito | 8 |
| `ProductoControladorTest` | Integración de la aplicación web con MockMvc + H2 | 10 |
| `ProductoApiControladorTest` | Integración de la API REST con MockMvc + H2 | 9 |

## Estándares de codificación

- Nombres en español y descriptivos; clases en `PascalCase`, métodos y variables en `camelCase`, constantes en
  `MAYUSCULAS_CON_GUION`, paquetes en minúscula (`co.edu.sena.inventario.*`).
- Arquitectura por capas (modelo, repositorio, servicio, controlador) e inyección de dependencias por constructor.
- Comentarios Javadoc en clases y métodos públicos.
- Indentación de 4 espacios, codificación UTF-8.

## Control de versiones

El proyecto se trabajó con **Git** desde el inicio (ver `git log`). El enlace del repositorio remoto está en
`ENLACE_REPOSITORIO.txt`.
