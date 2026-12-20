# 🌋 Llanquihue Tour

Prototipo de sistema de gestión para **Llanquihue Tour**, agencia de turismo de la comuna de Llanquihue (Región de Los Lagos). Desarrollado en **Java 23** aplicando Programación Orientada a Objetos, con interfaz de **consola** y de **escritorio (Swing)**. Corresponde a la Evaluación Final Transversal de *Desarrollo Orientado a Objetos I*.

---

## 📑 Contenido

1. [Descripción general](#-descripción-general)
2. [Cómo se resuelve el caso](#-cómo-se-resuelve-el-caso)
3. [Arquitectura y paquetes](#-arquitectura-y-paquetes)
4. [Resumen de clases](#-resumen-de-clases)
5. [Diagramas](#-diagramas)
6. [Archivos de datos](#-archivos-de-datos-txt)
7. [Manejo de errores](#-manejo-de-errores)
8. [Principios de POO aplicados](#-principios-de-poo-aplicados)
9. [Funcionalidades](#-funcionalidades)
10. [Cómo clonar y ejecutar](#-cómo-clonar-y-ejecutar)
11. [Limitaciones y mejoras futuras](#-limitaciones-y-mejoras-futuras)

---

## 📋 Descripción general

La agencia gestionaba sus operaciones de forma manual (correo, WhatsApp, planillas separadas), con datos duplicados, reservas con riesgo de sobreventa y sin diferenciar clientes, guías y proveedores. Este prototipo es una **base técnica reutilizable** que:

- Modela las **personas** de la agencia (clientes, guías, proveedores de transporte y alojamiento) y sus **vehículos**.
- Modela los **paquetes turísticos** (ruta gastronómica, excursión cultural, paseo lacustre) con su guía, proveedores e itinerario de paradas.
- Gestiona **reservas** controlando los cupos para evitar la sobreventa.
- **Carga los datos desde archivos `.txt`** e informa cada línea inválida sin detenerse.
- Permite operar por **consola** (menú) o por **interfaz gráfica** (Swing).

> No es un sistema comercial final: los datos viven en memoria durante la ejecución (ver [limitaciones](#-limitaciones-y-mejoras-futuras)).

---

## 🎯 Cómo se resuelve el caso

| Problemática del caso | Solución en el sistema |
|---|---|
| Información duplicada y sin validar | `Rut`, `Direccion` y `Validador` validan al crear los objetos; `GestorPersonas` y `GestorPaquetes` rechazan RUT y códigos repetidos |
| Reservas manuales, sobreventa | `Reserva` descuenta cupos al crearse; si no alcanzan lanza `CupoInsuficienteException`; cancelar devuelve los cupos |
| Personas sin categorizar | Jerarquía `Persona` → `Cliente`, `Guia`, `Proveedor` (→ `OperadorTransporte`, `ProveedorAlojamiento`) |
| Sin trazabilidad de paquetes | `PaqueteTuristico` guarda guía, lista de proveedores, itinerario de `Parada` y precio calculado |
| Poca reutilización | Clases base abstractas, interfaz `Registrable`, y componentes genéricos (`PanelListado<T>`, `PanelFormulario<T>`, `LectorArchivos`) |
| Diseño poco modular | Paquetes `model`, `data`, `utils`, `app` y `ui` con responsabilidades separadas |

---

## 🗂️ Arquitectura y paquetes

```text
Llanquihue-Tour/
├── src/
│   ├── model/    entidades del dominio (sin dependencias de otras capas)
│   ├── utils/    excepciones, validaciones y lectura de archivos .txt
│   ├── data/     gestores con las colecciones y las reglas de negocio
│   ├── app/      aplicación de consola (menú)
│   └── ui/       interfaz gráfica Swing
├── resources/    archivos .txt de datos de prueba
└── README.md
```

Las capas solo dependen hacia abajo, y el modelo no conoce a nadie:

```mermaid
flowchart TD
    app["app (consola)"] --> data
    ui["ui (Swing)"] --> data
    data --> utils
    data --> model
    utils --> model
```

Los errores **se lanzan** en `model`, `data` y `utils`, y **se muestran** solo en `app` y `ui`. Así consola y GUI reutilizan exactamente la misma lógica.

---

## 🧩 Resumen de clases

### Paquete `model`

| Clase | Tipo | Función |
|---|---|---|
| `Registrable` | Interfaz | Contrato común: `registrar()` y `mostrarDatos()` |
| `Persona` | Abstracta | Datos comunes (nombre, apellido, `Rut`, `Direccion`, email, teléfono) con setters validados |
| `Cliente` | Extiende `Persona` | `idCliente`, nacionalidad y sus reservas |
| `Guia` | Extiende `Persona` | Idiomas, años de experiencia, especialidades; `esSenior()`, `hablaIdioma()` |
| `Proveedor` | Extiende `Persona` | Código, empresa y `TipoProveedor` |
| `OperadorTransporte` | Extiende `Proveedor` | Flota de `Vehiculo`; `agregarVehiculo()` (sobrecargado), `capacidadTotal()` |
| `ProveedorAlojamiento` | Extiende `Proveedor` | Estrellas (1-5) y habitaciones |
| `Vehiculo` | Implementa `Registrable` | Patente, marca, capacidad; `esBus()` |
| `Rut` | Objeto de valor | Valida formato y dígito verificador (módulo 11) |
| `Direccion` | Objeto de valor | Calle, número, comuna y región |
| `Parada` | Clase | Punto del itinerario: código, lugar, hora (`HH:mm`), descripción |
| `PaqueteTuristico` | Abstracta | Guía, proveedores, itinerario, cupos; `calcularPrecio()` abstracto y sobrecargado |
| `RutaGastronomica` | Extiende `PaqueteTuristico` | Suma $8.000 por persona si incluye almuerzo |
| `ExcursionCultural` | Extiende `PaqueteTuristico` | Suma $3.000 por persona si incluye museo |
| `PaseoLacustre` | Extiende `PaqueteTuristico` | Recargo del 10 % por la embarcación |
| `Reserva` | Implementa `Registrable` | Cliente + paquete + fecha + personas; `confirmar()`, `cancelar()`, `reactivar()` |
| `EstadoReserva`, `TipoProveedor` | Enums | Estados de una reserva y tipos de proveedor |

### Paquete `utils`

| Clase | Función |
|---|---|
| `RutInvalidoException`, `DatoInvalidoException`, `CupoInsuficienteException` | Excepciones personalizadas (verificadas) |
| `Validador` | Validaciones estáticas reutilizadas por los setters (texto, entero positivo, email, teléfono) |
| `LectorArchivos` | Lee los `.txt` en UTF-8 con un único método genérico `cargar(...)` y un parser por archivo |
| `ResultadoCarga<T>` | Objetos cargados + errores con archivo y número de línea |

### Paquete `data`

| Clase | Colección | Función |
|---|---|---|
| `GestorPersonas` | `ArrayList<Persona>` | Agregar sin RUT duplicado, buscar por RUT/nombre, filtrar por tipo o idioma, contar con `instanceof` |
| `GestorPaquetes` | `ArrayList<PaqueteTuristico>` | Agregar sin código duplicado, buscar y filtrar por tipo, precio, cupo, guía o proveedor |
| `GestorReservas` | `ArrayList<Reserva>` + `Stack<Reserva>` | Crear (código automático), confirmar, cancelar y **deshacer la última cancelación** (pila) |
| `Agencia` | — | Agrupa los tres gestores y carga todos los archivos; la usan consola y GUI |

### Paquetes `app` y `ui`

| Clase | Función |
|---|---|
| `app.Main` | Punto de entrada de la consola |
| `app.MenuPrincipal` | Menú de 13 opciones; atrapa y muestra los errores |
| `app.EntradaConsola` | Lectura por consola que **vuelve a preguntar** si el dato es inválido |
| `ui.VentanaPrincipal` | `JFrame` con pestañas (Personas, Paquetes, Reservas, Nuevo cliente, Nueva reserva, Carga de datos) |
| `ui.PanelListado<T extends Registrable>` | Listado genérico con buscador y detalle; sirve para cualquier entidad |
| `ui.PanelFormulario<T extends Registrable>` | Formulario genérico abstracto: diseño, botones y errores; cada subclase implementa `crearEntidad()` |
| `ui.PanelCliente`, `ui.PanelReserva` | Formularios concretos |
| `ui.UtilidadesUI` | Métodos genéricos compartidos (`llenarCombo`, `describir`, cuadros de mensaje) |

---

## 📐 Diagramas

### Herencia, interfaz y composición

`◆` (composición) indica que el objeto contenido pertenece al contenedor y no existe por sí solo.

```mermaid
classDiagram
    direction TB

    class Registrable {
        <<interface>>
        +registrar() String
        +mostrarDatos() String
    }

    class Persona {
        <<abstract>>
        -String nombre
        -String apellido
        -String email
        -String telefono
        +getNombreCompleto() String
    }
    class Rut {
        -String numero
    }
    class Direccion {
        -String calle
        -int numero
        -String comuna
        -String region
    }
    class Cliente {
        -String idCliente
        -String nacionalidad
        +agregarReserva(Reserva)
    }
    class Guia {
        -List~String~ idiomas
        -int aniosExperiencia
        -List~String~ especialidades
        +esSenior() boolean
        +hablaIdioma(String) boolean
    }
    class Proveedor {
        -String codigo
        -String empresa
        -TipoProveedor tipo
    }
    class OperadorTransporte {
        +agregarVehiculo(Vehiculo)
        +capacidadTotal() int
    }
    class ProveedorAlojamiento {
        -int estrellas
        -int habitaciones
    }
    class Vehiculo {
        -String patente
        -String marca
        -int capacidad
        +esBus() boolean
    }

    class PaqueteTuristico {
        <<abstract>>
        -String codigo
        -String nombre
        -double precioBase
        -int cupos
        +calcularPrecio(int)* double
        +calcularPrecio(int, double) double
        +reservarCupos(int)
        +liberarCupos(int)
    }
    class RutaGastronomica
    class ExcursionCultural
    class PaseoLacustre
    class Parada {
        -String codigo
        -String lugar
        -String hora
    }
    class Reserva {
        -String codigo
        -LocalDate fecha
        -int personas
        -double total
        -EstadoReserva estado
        +confirmar()
        +cancelar()
    }

    Registrable <|.. Persona
    Registrable <|.. Vehiculo
    Registrable <|.. PaqueteTuristico
    Registrable <|.. Reserva

    Persona <|-- Cliente
    Persona <|-- Guia
    Persona <|-- Proveedor
    Proveedor <|-- OperadorTransporte
    Proveedor <|-- ProveedorAlojamiento

    PaqueteTuristico <|-- RutaGastronomica
    PaqueteTuristico <|-- ExcursionCultural
    PaqueteTuristico <|-- PaseoLacustre

    Persona *-- Rut
    Persona *-- Direccion
    OperadorTransporte *-- Vehiculo : flota
    PaqueteTuristico *-- Parada : itinerario
    Cliente "1" o-- "*" Reserva
    Reserva --> Cliente
    Reserva --> PaqueteTuristico
    PaqueteTuristico --> Guia
    PaqueteTuristico --> Proveedor : proveedores
```

### Gestores y colecciones

```mermaid
classDiagram
    class Agencia {
        +cargarDatos(Path) List~String~
    }
    class GestorPersonas {
        -ArrayList~Persona~ personas
    }
    class GestorPaquetes {
        -ArrayList~PaqueteTuristico~ paquetes
    }
    class GestorReservas {
        -ArrayList~Reserva~ reservas
        -Stack~Reserva~ historialCancelaciones
    }
    Agencia *-- GestorPersonas
    Agencia *-- GestorPaquetes
    Agencia *-- GestorReservas
```

### Modelo entidad-relación

Cada `.txt` corresponde a una entidad. `Direccion` y `Rut` no son tablas: están incluidos dentro de `PERSONA`.

```mermaid
erDiagram
    PERSONA ||--o| CLIENTE : "es un"
    PERSONA ||--o| GUIA : "es un"
    PERSONA ||--o| PROVEEDOR : "es un"
    PROVEEDOR ||--o{ VEHICULO : "flota (solo transporte)"
    CLIENTE ||--o{ RESERVA : realiza
    PAQUETE ||--o{ RESERVA : "es reservado en"
    GUIA ||--o{ PAQUETE : dirige
    PAQUETE }o--o{ PROVEEDOR : usa
    PAQUETE }o--o{ PARADA : "itinerario"

    PERSONA {
        string rut PK
        string nombre
        string apellido
        string email
        string telefono
        string direccion
    }
    CLIENTE {
        string idCliente
        string nacionalidad
    }
    GUIA {
        string idiomas
        int aniosExperiencia
        string especialidades
    }
    PROVEEDOR {
        string codigo PK
        string empresa
        string tipo
    }
    VEHICULO {
        string patente PK
        string marca
        int capacidad
    }
    PAQUETE {
        string codigo PK
        string tipo
        string nombre
        double precioBase
        int cupos
    }
    PARADA {
        string codigo PK
        string lugar
        string hora
        string descripcion
    }
    RESERVA {
        string codigo PK
        date fecha
        int personas
        double total
        string estado
    }
```

---

## 📄 Archivos de datos (`.txt`)

Ubicados en `resources/`. Codificación **UTF-8**, campos separados por `;`. Las líneas vacías y las que empiezan con `#` se ignoran. Las listas dentro de un campo se separan con `,`.

| Archivo | Campos |
|---|---|
| `clientes.txt` | `rut;nombre;apellido;calle;numero;comuna;region;email;telefono;idCliente;nacionalidad` |
| `guias.txt` | `rut;nombre;apellido;calle;numero;comuna;region;email;telefono;idiomas;anios;especialidades` |
| `proveedores.txt` | `codigo;tipo;rut;nombre;apellido;calle;numero;comuna;region;email;telefono;empresa;estrellas;habitaciones` |
| `vehiculos.txt` | `patente;marca;capacidad;codigoProveedorTransporte` |
| `paradas.txt` | `codigo;lugar;hora;descripcion` |
| `paquetes.txt` | `tipo;codigo;nombre;descripcion;precioBase;cupos;rutGuia;codigosProveedores;codigosParadas;extra1;extra2` |
| `reservas.txt` | `codigo;rutCliente;codigoPaquete;fecha;personas;estado` |

Los archivos de ejemplo incluyen **una o más líneas inválidas a propósito** (RUT con dígito incorrecto, email sin `@`, tipo desconocido, cupos insuficientes, etc.) para mostrar cómo se informan los errores.

> Orden de carga: personas → vehículos → paradas → paquetes → reservas, porque cada archivo referencia datos del anterior.

---

## 🛡️ Manejo de errores

| Tipo de error | Excepción | Qué ocurre |
|---|---|---|
| RUT con formato o dígito incorrecto | `RutInvalidoException` | La línea se omite (archivo) o se vuelve a pedir el dato (consola/GUI) |
| Dato vacío, número negativo, email o teléfono inválido | `IllegalArgumentException` | Ídem |
| Archivo mal formado o referencia inexistente | `DatoInvalidoException` | Se informa `archivo, línea N: motivo` y se sigue con la siguiente línea |
| Reservar más cupos de los disponibles | `CupoInsuficienteException` | La reserva no se crea y los cupos no cambian |
| Cancelar dos veces, confirmar una cancelada | `IllegalStateException` | Se muestra el motivo |

---

## 🧠 Principios de POO aplicados

| Principio | Dónde |
|---|---|
| **Encapsulamiento** | Atributos `private`; getters/setters con validación; las listas se devuelven como copias |
| **Constructores y `toString()`** | Todas las clases del modelo |
| **Composición** | `Persona` contiene `Rut` y `Direccion`; `OperadorTransporte` contiene `Vehiculo`; `PaqueteTuristico` contiene `Parada`; `Cliente` contiene `Reserva` |
| **Herencia** | `Persona` → `Cliente`/`Guia`/`Proveedor` → subclases; `PaqueteTuristico` → 3 tipos |
| **Interfaces** | `Registrable`, implementada por clases sin herencia común (`Persona`, `Vehiculo`, `PaqueteTuristico`, `Reserva`) |
| **Polimorfismo** | `calcularPrecio()` y `mostrarDatos()` sobrescritos con `@Override`; `List<Registrable>` recorrida en el resumen general |
| **Sobrecarga** | `PaqueteTuristico.calcularPrecio(int)` / `calcularPrecio(int, double)`; `OperadorTransporte.agregarVehiculo(Vehiculo)` / `agregarVehiculo(String, String, int)` |
| **`instanceof`** | `GestorPersonas.contarPorTipo()` y el resumen general de la consola |
| **Excepciones personalizadas** | Paquete `utils` |
| **Colecciones** | `ArrayList` en los gestores, `Stack` para deshacer cancelaciones |
| **Genéricos** | `PanelListado<T>`, `PanelFormulario<T>`, `ResultadoCarga<T>`, `GestorPersonas.listarPorTipo(Class<T>)`, `UtilidadesUI.llenarCombo` |
| **Archivos externos** | `LectorArchivos` lee los `.txt` y los convierte en objetos |

---

## ✅ Funcionalidades

### Consola (`app.Main`)

1. Listar personas (clientes, guías, proveedores o todas)
2. Buscar persona por RUT o nombre
3. Filtrar guías por idioma
4. Listar paquetes
5. Filtrar paquetes (precio máximo, tipo, cupo para N personas)
6. Detalle de un paquete y cotización con descuento
7. Registrar un cliente nuevo
8. Crear reserva
9. Confirmar reserva
10. Cancelar reserva (devuelve los cupos)
11. Deshacer la última cancelación
12. Listar reservas (todas, por cliente o por estado)
13. Resumen general de todas las entidades `Registrable`

### Interfaz gráfica (`ui.VentanaPrincipal`)

- **Personas / Paquetes / Reservas:** listados con buscador por texto y panel de detalle.
- **Reservas:** botones *Confirmar*, *Cancelar* y *Deshacer última cancelación*.
- **Nuevo cliente / Nueva reserva:** formularios con validación; los errores se muestran en un cuadro de diálogo.
- **Carga de datos:** informe de los archivos leídos y de cada línea con error.

---

## 🚀 Cómo clonar y ejecutar

### Requisitos

- **JDK 23** (o superior)
- IntelliJ IDEA (recomendado) o cualquier terminal con `javac`

### Clonar

```bash
git clone <URL-DEL-REPOSITORIO>
cd Llanquihue-Tour
```

### Opción A: IntelliJ IDEA

1. Abrir la carpeta del proyecto (`File > Open`).
2. Clic derecho en `src` → *Mark Directory as* → **Sources Root**.
3. Verificar el SDK en `File > Project Structure` (Java 23).
4. Ejecutar:
   - **Consola:** `src/app/Main.java`
   - **Interfaz gráfica:** `src/ui/VentanaPrincipal.java`
5. El *working directory* de la configuración de ejecución debe ser la **raíz del proyecto**, para que se encuentre la carpeta `resources/`.
6. Si las tildes se ven mal, agregar `-Dfile.encoding=UTF-8` en *VM options*.

### Opción B: terminal (PowerShell)

```powershell
mkdir out
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -Dfile.encoding=UTF-8 -cp out app.Main
java -Dfile.encoding=UTF-8 -cp out ui.VentanaPrincipal
```

Ambos programas aceptan como argumento una carpeta alternativa con los `.txt`:

```powershell
java -cp out app.Main "C:\ruta\a\mis\datos"
```

### Prueba rápida sugerida

1. Ejecutar la consola y observar el informe de carga con los errores por línea.
2. Opción **8**: reservar 5 personas en `TOUR001` (solo quedan 2 cupos) → se rechaza.
3. Opción **7**: registrar un cliente con un RUT de dígito incorrecto → vuelve a preguntar.
4. Opción **10** y luego **11**: cancelar una reserva y deshacer la cancelación.
5. Abrir la GUI y repetir desde las pestañas.

---

## 🔮 Limitaciones y mejoras futuras

- [ ] Persistencia: los registros nuevos viven solo en memoria y se pierden al cerrar (la carga inicial sí se lee de los `.txt`).
- [ ] Una misma persona no puede tener dos roles (un RUT = una persona).
- [ ] Formularios para registrar guías, proveedores y paquetes desde la GUI.
- [ ] Pruebas automáticas con JUnit 5.
- [ ] Generar un `.jar` ejecutable.

---

## 👤 Autoría

Proyecto académico — *Desarrollo Orientado a Objetos I*, Evaluación Final Transversal.

**Autora Madeleine Vergara_
