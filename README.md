# Explorador CIM UC — Centro de Innovación en Madera

Aplicación Móvil Android (Kotlin + Jetpack Compose + MVVM) + Microservicio Backend (Spring Boot 3 + H2 Database) para las Evaluaciones Parciales 4 y 5 de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles**.

Permite explorar el catálogo técnico del **Centro de Innovación en Madera (CIM UC)** y la **Pontificia Universidad Católica de Chile (PUC)**, consultar indicadores económicos de edificación en tiempo real vía **API Externa**, sincronizar solicitudes de contacto mediante un **Microservicio propio en Spring Boot**, guardar favoritos con **DataStore**, y gestionar perfil con cámara/galería.

---

## 📱 Pantallas de la Aplicación

| Pantalla | Qué muestra / Funcionalidad |
|---|---|
| **Splash Screen** | Animación institucional con logotipos **CIM UC / PUC**, transición con escala y transparencia. |
| **Explorar** | Menú lateral (Drawer), buscador, filtros, lista adaptable y **Banner de Indicadores Económicos de Edificación (API Externa Retrofit)**. |
| **Detalle** | Descripción completa, botón animado de favoritos y contenidos relacionados. |
| **Guardados** | Colección de contenidos guardados en persistencia local (**DataStore Preferences**). |
| **Mi Perfil** | Gestión de fotografía circular mediante **Cámara / Galería** (FileProvider). |
| **Contacto** | Formulario validado (nombre, correo, teléfono y empresa opcionales, mensaje) enviado en tiempo real al **Microservicio Spring Boot**. |
| **Resumen & Backend** | Confirmación animada y **gestión CRUD completa en tiempo real** del microservicio Spring Boot (listar, **editar** con diálogo y eliminar registros). |

---

## 🌐 Endpoints y Conexiones Externas

### 1. API Externa (Retrofit + Gson)
- **Proveedor:** `https://mindicador.cl/api`
- **Uso:** Obtención en tiempo real de los valores de **UF**, **Dólar** y **UTM** para la estimación de costos en proyectos de construcción e innovación en madera en Chile.

### 2. Microservicio Backend Propio (Spring Boot 3 + Spring Data JPA + H2)
- **Base URL:** `http://10.0.2.2:8080/api/contactos` (o `http://localhost:8080/api/contactos`)
- **Endpoints CRUD disponibles:**
  - `GET /api/contactos` — Listar todas las solicitudes enviadas.
  - `POST /api/contactos` — Crear una nueva solicitud de contacto desde la app móvil.
  - `GET /api/contactos/{id}` — Obtener una solicitud por ID.
  - `PUT /api/contactos/{id}` — Actualizar una solicitud existente.
  - `DELETE /api/contactos/{id}` — Eliminar una solicitud del servidor.

---

## 🏗️ Estructura del Proyecto (MVVM + Microservicio)

```
Explorador-CIM-UC/
├── app/src/main/java/com/example/innovamadera_grupo2/
│   ├── MainActivity.kt            Contenedor principal
│   ├── data/
│   │   ├── remote/                BackendApiService, ExternalApiService
│   │   ├── model/                 IndicadoresDto, ContactoBackendDto
│   │   └── FavoritosDataStore.kt  Persistencia DataStore
│   ├── model/                     Modelos de dominio (Contenido, ContactoUiState, etc.)
│   ├── navigation/                Screen (rutas sealed class), AppNavigation (NavHost)
│   ├── repository/                BackendRepository, ExternalApiRepository, ContenidoRepository
│   ├── viewmodel/                 MainViewModel, ExplorarViewModel, FavoritosViewModel, ContactoViewModel
│   └── ui/
│       ├── components/            BarraSuperior, BarraInferior, FiltrosExplorar, TarjetaContenido (BannerIndicadores en ExplorarScreen)
│       └── screens/               SplashScreen, ExplorarScreen, DetalleScreen, GuardadosScreen, ContactoScreen, ResumenScreen
├── app/src/test/                  Pruebas unitarias (Kotest + JUnit 5 + MockK)
├── app/src/androidTest/           Pruebas de UI (Compose UI Test)
│
└── backend/innovamadera-backend/   Microservicio Spring Boot
    ├── pom.xml                    Configuración Maven (Java 17, Spring Boot 3, JPA, H2, Validation)
    ├── src/main/java/com/innovamadera/backend/
    │   ├── InnovaMaderaBackendApplication.java
    │   ├── controller/ContactoController.java  Endpoints REST CRUD
    │   ├── controller/ManejadorErrores.java    Respuestas 400 de validación
    │   ├── entity/ContactoEntity.java          Entidad JPA validada
    │   └── repository/ContactoRepository.java  JPA Repository
    └── src/test/java/com/innovamadera/backend/
        └── controller/ContactoControllerTest.java  Pruebas del controlador (MockMvc)
```

---

## 🧪 Pruebas (Guía 15: Kotest + JUnit 5 + MockK + Compose UI Test)

**Pruebas unitarias** (`app/src/test`, estrategia de testing híbrido con **Kotest** sobre **JUnit 5**, **MockK** para simular dependencias y **kotlinx-coroutines-test** para las corrutinas). Ninguna usa red real: los repositorios y servicios Retrofit se simulan.

| Archivo | Qué valida |
|---|---|
| `ContactoViewModelTest` | Validación del formulario, GET inicial, POST (éxito y falla sin navegar), **PUT** (válido e inválido) y DELETE |
| `BackendRepositoryTest` | Repositorio del microservicio con `BackendApiService` simulado (listar, crear, **actualizar**, eliminar, errores de red/404) |
| `ExternalApiRepositoryTest` | Consumo de mindicador.cl: formato de UF/dólar/UTM, `N/D` y manejo de errores |
| `ExplorarViewModelTest` | Búsqueda, filtros, carga de indicadores de la API externa |
| `ContenidoRepositoryTest` | Búsqueda, obtención por ID y relacionados del catálogo local |
| `MainViewModelTest` | Eventos de navegación (`NavigateTo`, `PopBackStack`) |

**Pruebas de UI** (`app/src/androidTest`, Compose UI Test): `BannerIndicadoresTest` y `ContactoScreenTest` (requieren emulador o dispositivo).

**Pruebas del backend** (`backend/.../ContactoControllerTest`): `@WebMvcTest` con MockMvc (200, 201, 400 por validación y 404).

Ejecución:
```bash
./gradlew testDebugUnitTest            # unitarias (Kotest/JUnit 5)
./gradlew connectedDebugAndroidTest    # UI (emulador o dispositivo conectado)
cd backend/innovamadera-backend && mvn test
```

---

## 🔑 Firma Digital y APK Release

El proyecto cuenta con configuración de firma digital en `app/build.gradle.kts` (`signingConfigs.release`):
- **Keystore:** `app/innovamadera.jks`
- **Alias:** `innova_key`
- **Algoritmo:** RSA 2048 bits (válido por 10.000 días)
- **Ubicación del APK generado:** `app/build/outputs/apk/release/app-release.apk`

Comando de compilación:
```bash
./gradlew assembleRelease
```

---

## 🚀 Pasos para Ejecutar

**Requisitos:** Java 17+ y Maven 3.9+ (comprobar con `java -version` y `mvn -v`).

1. **Iniciar el Backend Spring Boot:**
   ```bash
   cd backend/innovamadera-backend
   mvn spring-boot:run
   ```
   *(Puerto 8080, base de datos H2 en archivo (`./data`, persiste al reiniciar). Comprobar en `http://localhost:8080/api/contactos`. Si `mvn` no se reconoce en Windows, usar la ruta completa a `mvn.cmd` y definir `JAVA_HOME`.)*

2. **Iniciar la Aplicación Android:**
   * Abrir el proyecto en Android Studio y esperar el Gradle Sync.
   * Ejecutar en el **emulador** (*Medium Phone*).
   * La app se conecta al microservicio (`10.0.2.2:8080`) y a la API Externa.

> `10.0.2.2` solo funciona en el emulador, no en un teléfono físico. Run (▶) instala la versión debug y el APK firmado instala la release: hay que desinstalar una antes de instalar la otra.
---

## 👥 Integrantes y Trabajo Colaborativo

**Equipo N°2:**
- Carlos Pinilla
- Matías Chávez
- Matías Gómez
- Enmanuel Chirinos

**Planificación:**
- **GitHub:** Commits técnicos organizados por componente y desarrollador.
- **Trello:** Tablero de planificación con historias de usuario y tareas en *Por hacer / En curso / Finalizado*. / https://trello.com/b/TBAG0nST
