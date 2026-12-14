# AndesCamp — Sistema de Gestión de Arriendo de Equipamiento

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX** y **MySQL (JDBC)** bajo una arquitectura en capas (`model`, `dao`, `service`, `controller`, `view`, `util`, `exception`) para la gestión de clientes, inventario y arriendos de equipamiento de camping.

---

## 1. Configuración de Base de Datos y Credenciales

1. **Creación del esquema y datos iniciales:**
   * Abre **MySQL Workbench** e inicia sesión en tu servidor local.
   * Abre y ejecuta completo el script ubicado en **`scripts/AndesCampScript.sql`**.
   * Verifica que se haya creado la base de datos `andescamp` con las tablas `cliente`, `tipo_equipo`, `estado_arriendo` y `equipo_camping`, además de los registros catálogo y clientes de prueba.

2. **Credenciales de conexión (JDBC):**
   * **Motor:** MySQL 8.0 o superior
   * **Host / Puerto:** `localhost:3306`
   * **Base de datos:** `andescamp`
   * **URL JDBC:** `jdbc:mysql://localhost:3306/andescamp?useSSL=false&serverTimezone=UTC`
   * **Usuario:** `root`
   * **Contraseña:** *(cambiar la constante `CLAVE` por la clave local de MySQL en la clase de conexión `src/main/java/cl/duoc/andescamp/connection/ConexionBD.java`)*

---

## 2. Requisitos y Ejecución del Proyecto

1. **Requisitos previos:**
   * **Java Development Kit (JDK):** Versión 21
   * **Gestor de dependencias:** Apache Maven 3.8 o superior
   * **Base de datos:** MySQL Server 8.0+ activo (y MySQL Workbench)
   * **IDE recomendado:** IntelliJ IDEA

2. **Formas de ejecución:**
   * **Opción A — Desde terminal (CMD / PowerShell):**
     Ubícate en la carpeta raíz del proyecto (donde está el `pom.xml`) y ejecuta:
     ```bash
     mvn clean javafx:run
     ```
   * **Opción B — Desde IntelliJ IDEA:**
     1. Abre la pestaña lateral **Maven** y haz clic en **Reload All Maven Projects**.
     2. Ejecuta la clase principal **`cl.duoc.andescamp.Launcher`**.

---

## 3. Estructura del Proyecto

```text
AndesCamp/
├── scripts/
│   └── AndesCampScript.sql          # Script de creación de BD, tablas, restricciones y carga inicial
├── src/
│   └── main/
│       ├── java/cl/duoc/andescamp/
│       │   ├── connection/          # Conexión a base de datos (ConexionBD)
│       │   ├── controller/          # Controladores JavaFX (MainController)
│       │   ├── dao/                 # Persistencia JDBC (interfaces e implementaciones MySQL)
│       │   ├── exception/           # Excepciones personalizadas (Validacion, ReglaNegocio, Persistencia)
│       │   ├── model/               # Entidades de dominio y enumeraciones
│       │   ├── service/             # Lógica y reglas de negocio (ArriendoService)
│       │   ├── util/                # Validaciones
│       │   ├── App.java             # Inicialización de escena JavaFX
│       │   └── Launcher.java        # Punto de entrada principal
│       └── resources/cl/duoc/andescamp/view/
│           └── main-view.fxml       # Interfaz gráfica JavaFX
└── pom.xml                          # Dependencias (JavaFX, MySQL Connector/J) y plugins Maven
```

---

## 4. Modelo de Dominio y Reglas de Negocio

* **Herencia en tabla única (`equipo_camping`):** Soporta tres tipos de equipamiento (`Carpa`, `Saco de dormir` y `Cocinilla`), cada uno con sus atributos y restricciones técnicas específicas.
* **Flujo de estados del arriendo:** Control estrictamente secuencial mediante `ArriendoService`:
  `Reservado` → `Entregado` → `Devuelto`.
* **Validaciones de integridad y negocio:**
  * Verificación de RUT chileno (formato y dígito verificador).
  * Control de máximo de 3 equipos por cliente (R2) y de 4 carpas, 6 sacos y 3 cocinillas activos (R3).
  * Validación de rangos en años de compra (`>= 2015`), días de arriendo (`1` a `30`) y parámetros técnicos por tipo de equipo.

---

## 5. Equipo de Desarrollo

* Camilo Tapia
* Fernando Durán