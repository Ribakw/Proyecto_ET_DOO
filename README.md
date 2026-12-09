# ArchivoSeguro

Aplicación de escritorio para gestionar las solicitudes de un servicio ficticio de **digitalización documental**. Reemplaza las planillas que provocaban códigos duplicados y errores de cobro: registra solicitudes de tipo **Escaneo** y **Microfilm**, calcula su valor en pesos chilenos y guarda todo en una base de datos MySQL.

Proyecto desarrollado para la **Evaluación Final Transversal (EFT)** de la asignatura **DSY1102 – Desarrollo Orientado a Objetos**.

> Todos los datos (organizaciones, correos, solicitudes) son ficticios.

## Integrantes

| Integrante | Usuario de GitHub |
| --- | --- |
| _Joaquín Antonio San Juan Gonzalez_ | _@joaquinsanjuan608 |
| _Kabir Aramis Munoz Meneses_ | _@Ribakw_ |

- **Docente:** ar.vargas@profesor.duoc.cl
- **Variantes asignadas:** R4 (descuento por cantidad de solicitudes) e I1 (tema visual acorde al contexto)

## Tecnologías

- Java (JDK 17 o superior; sugerido 21)
- JavaFX 21 con vistas FXML y hoja de estilos CSS
- Maven
- MySQL 8 con JDBC (MySQL Connector/J 8.4)
- IntelliJ IDEA

## Funcionalidades

| Requisito | Descripción |
| --- | --- |
| RF1 | Registrar una solicitud en una ventana secundaria, eligiendo una organización existente o registrando una nueva en ese momento. |
| RF2 | Listar las solicitudes en una tabla (código, tipo, organización, estado y valor calculado). |
| RF3 | Buscar en tiempo real por código o por nombre de la organización, sin botón de confirmación. |
| RF4 | Editar la solicitud seleccionada con el formulario precargado. El código queda bloqueado y se puede cancelar sin cambios. |
| RF5 | Eliminar la solicitud seleccionada solo después de confirmar. Si no hay selección, se informa al usuario. |
| RF6 | Al elegir Escaneo o Microfilm se habilitan únicamente los campos propios del tipo; los demás no se procesan. |
| RF7 | Hoja de estilos CSS propia aplicada a todas las vistas, formularios y cuadros de diálogo. |
| RF8 | Los datos se guardan exclusivamente en MySQL y se recuperan al volver a abrir la aplicación. |

### Variantes asignadas

- **R4:** si una organización tiene **3 o más solicitudes**, cada una de ellas recibe un **10 % de descuento**. El descuento se recalcula cada vez que cambia la cantidad (al registrar, eliminar o reasignar una solicitud). En la tabla se indica con `(-10%)` junto al valor.
- **I1:** tema visual con azul marino, papel crema y un acento ámbar, pensado para un archivo documental.

## Reglas de negocio

**Valor de cada solicitud (sin descuento):**

| Tipo | Fórmula | Tarifas |
| --- | --- | --- |
| Escaneo | lotes × páginas × tarifa | Resolución normal: $50 por página · Alta: $150 por página |
| Microfilm | lotes × (tarifa por formato + recargo por indexación) | PDF: $2.000 · TIFF: $3.500 · Simple: $0 · Detallada: $500 |

**Ejemplos de comprobación (sin R4):**

- `DIG-0001`: Escaneo, 2 lotes, 10 páginas, alta → **$3.000**
- `DIG-0002`: Microfilm, 3 lotes, TIFF, detallada → **$12.000**

**Validaciones:**

- Código de solicitud con formato `DIG-0001`, único e inmutable después del registro. Toda solicitud nueva inicia en estado **Pendiente**.
- Código de organización con formato `ENT-0001`, nombre obligatorio y correo con formato válido.
- Descripción obligatoria, cantidad de lotes entre 1 y 100, páginas entre 1 y 500, y opciones válidas para cada tipo.
- Los errores se informan con mensajes descriptivos, mediante excepciones específicas.

## Arquitectura

El proyecto separa modelo, vistas y controladores (MVC) y aísla el acceso a datos con los patrones DAO y Repository.

```
src/main/java/duoc/cl/archivoseguro
├── MainApp.java / Launcher.java       Inicio de la aplicación
├── model/                             Modelo de negocio
│   ├── OrdenDigitalizacion            Clase abstracta (datos comunes y calcularValor())
│   ├── Escaneo, Microfilm             Subtipos que redefinen calcularValor()
│   ├── Resumible                      Interfaz de negocio (obtenerResumen())
│   └── Organizacion                   Entidad relacionada (1 organización : N solicitudes)
├── exception/                         Excepciones de validación y de persistencia
├── controller/                        Controladores JavaFX (solo hablan con el Repository)
├── repository/                        ArchivoSeguroRepository (punto único de acceso a datos)
├── dao/                               Interfaces DAO e implementaciones JDBC
└── util/                              Conexión a la base de datos, formato y cuadros de diálogo

src/main/resources/duoc/cl/archivoseguro
├── view/                              principal.fxml, formulario.fxml
└── css/                               estilos.css
```

- Los controladores **solo interactúan con `ArchivoSeguroRepository`**.
- El Repository depende de las **interfaces** DAO, que recibe por constructor; nunca de sus implementaciones.
- Todo el SQL vive en las implementaciones DAO y usa `PreparedStatement`. El registro y la edición se ejecutan en una transacción.
- La tabla se actualiza solo después de que la base de datos confirma la operación.

## Modelo de datos

Los subtipos se guardan en tablas propias (relación 1:1 con la solicitud), por lo que no hay columnas vacías y el esquema cumple la tercera forma normal.

![MER normalizado](docs/MER_ArchivoSeguro.png)

El script de creación, con datos ficticios de prueba, está en [`sql/archivoseguro.sql`](sql/archivoseguro.sql).

## Cómo ejecutar el proyecto

### Requisitos previos

- JDK 17 o superior
- Maven (incluido en IntelliJ IDEA)
- MySQL Server 8 en ejecución

### Pasos

1. **Clonar** el repositorio y abrirlo en IntelliJ IDEA (se carga solo como proyecto Maven).
2. **Crear la base de datos**: abrir `sql/archivoseguro.sql` en MySQL Workbench y ejecutarlo completo. Crea la base `archivoseguro`, las tablas y los datos de prueba.
3. **Configurar la conexión**: copiar `config.properties.example` como `config.properties` en la raíz del proyecto y completar los datos:

   ```properties
   db.url=jdbc:mysql://localhost:3306/archivoseguro?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.usuario=root
   db.clave=SU_CLAVE
   ```

   Ajuste el puerto de `db.url` si su servidor MySQL no usa el 3306. El archivo `config.properties` no se sube a Git (está en `.gitignore`).
4. **Ejecutar** la clase `Launcher` desde IntelliJ, o bien con Maven:

   ```bash
   mvn javafx:run
   ```

Si la base de datos no está disponible, la aplicación muestra un mensaje de error y no informa operaciones exitosas.

## Flujo de trabajo en Git

- Repositorio público, con el docente como colaborador.
- Ambos integrantes trabajaron con sus propias cuentas y con commits descriptivos.
- `.gitignore` excluye compilados (`target/`), configuración del IDE y credenciales (`config.properties`).
