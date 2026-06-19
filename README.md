# FinTrack 💰
## 👥 Equipo

| Integrante           |
|----------------------|
| Sheyla Chuco Bravo   |
| Xiomara Garcia Silva |

## 🎯 Temática elegida

**Control de gastos e ingresos personales** — aplicación móvil Android dirigida a jóvenes universitarios peruanos para registrar y controlar sus movimientos financieros diarios.

## 🧠 Aplicación de MVVM

El proyecto separa la app en tres capas: las **Vistas** (Composables) solo dibujan la UI y notifican acciones del usuario, sin lógica de negocio; los **ViewModels** (uno por pantalla) exponen el estado mediante `StateFlow`/`UiState` y procesan esas acciones; y el **Repository** es la única clase que accede a Room y a Retrofit, de modo que ningún ViewModel toca las fuentes de datos directamente. Gracias a que Room expone los datos como `Flow`, cualquier cambio en la base de datos local se refleja automáticamente en la pantalla, sin necesidad de refrescos manuales.

## 📱 Capturas de pantalla

> 🚧 **Pendiente:** agregar las capturas reales aquí.
> Crea una carpeta `screenshots/` en la raíz del repositorio, coloca las imágenes ahí
> (por ejemplo `home.png`, `transaction.png`, `detail.png`, `exchange.png`) y reemplaza
> las rutas de la tabla siguiente.

|             Home              | Nuevo movimiento | Detalle | Tipo de cambio |
|:-----------------------------:|:---:|:---:|:---:|
| ![Home](screenshots/home.png) | ![Transaction](screenshots/transaction.png) | ![Detail](screenshots/detail.png) | ![Exchange](screenshots/exchange.png) |
 
---

## ✨ Descripción ampliada

Los jóvenes universitarios peruanos suelen manejar presupuestos mensuales reducidos, pero rara vez cuentan con un sistema formal para registrar sus movimientos. El uso masivo de pagos digitales (Yape, tarjetas) elimina la fricción natural del efectivo, haciendo que el dinero "se pierda" sin que el usuario note en qué se fue.

**FinTrack** resuelve esto con una experiencia de registro rápida e intuitiva — inspirada en apps como *Monefy* — donde registrar un gasto o ingreso toma menos de 10 segundos: monto → categoría → guardar.
 
---

## 🏗️ Arquitectura MVVM

El proyecto sigue estrictamente el patrón **Model-View-ViewModel**, con una capa adicional de **Repository** como única fuente de datos.

```
Vista (Compose)  →  ViewModel (StateFlow/UiState)  →  Repository  →  Room / Retrofit
      ↑                                                                    │
      └────────────────── recomposición automática ←─────── Flow reactivo ┘
```

- **Vista**: pantallas `@Composable`, solo dibujan y notifican acciones del usuario. No contienen lógica de negocio ni acceden a datos directamente.
- **ViewModel**: uno por pantalla (`HomeViewModel`, `TransactionViewModel`, `DetailViewModel`, `ExchangeViewModel`), expone el estado mediante `StateFlow<UiState>`.
- **Repository**: `MovimientoRepository` y `TipoCambioRepository` son la única puerta de entrada a Room y a la API respectivamente. Los ViewModels nunca acceden a `Room` o `Retrofit` de forma directa.
- **Reactividad**: `MovimientoDao.obtenerTodos()` devuelve un `Flow`, por lo que cualquier cambio en la base de datos local actualiza la UI automáticamente, sin necesidad de refrescos manuales.
---

## 🛠️ Stack tecnológico

| Tecnología | Uso en el proyecto |
|---|---|
| **Kotlin** | Lenguaje principal |
| **Jetpack Compose** | Construcción de toda la interfaz (sin XML) |
| **Navigation Compose** | Navegación entre pantallas con paso de argumentos |
| **Room** | Persistencia local de movimientos (CRUD completo) |
| **Retrofit + Gson** | Consumo de la API pública de tipo de cambio |
| **Coroutines + Flow** | Operaciones asíncronas y reactividad de datos |
| **ViewModel + StateFlow** | Gestión de estado de UI por pantalla |
| **Material 3** | Sistema de diseño, tema oscuro |

**API consumida:** [ExchangeRate-API](https://open.er-api.com) — endpoint `GET /v6/latest/PEN`, sin necesidad de API Key.
 
---

## 📂 Estructura del proyecto

```
app/src/main/java/com/tecsup/fintrack/
│
├── data/
│   ├── local/          # Movimiento (Entity), MovimientoDao, AppDatabase, Categorias
│   ├── remote/          # ExchangeApiService, RetrofitInstance
│   └── repository/      # MovimientoRepository, TipoCambioRepository
│
├── domain/
│   └── model/            # TipoCambioResponse
│
├── ui/
│   ├── home/             # HomeScreen + HomeViewModel
│   ├── transaction/      # TransactionScreen + TransactionViewModel
│   ├── detail/            # DetailBottomSheet + DetailViewModel
│   ├── exchange/          # ExchangeScreen + ExchangeViewModel
│   ├── navigation/        # FinTrackNavGraph
│   └── theme/              # Color, Theme, Type (tema oscuro)
│
└── MainActivity.kt
```
 
---

## ✅ Funcionalidades — Parte 1

- [x] CRUD completo de movimientos (crear, leer, actualizar, eliminar) con Room
- [x] Persistencia local: los datos se mantienen al cerrar y reabrir la app
- [x] Navegación con Navigation Compose y paso de argumentos (id, tipo de movimiento)
- [x] Consumo de API REST con Retrofit (tipo de cambio PEN → USD)
- [x] Manejo de estados de carga y error en la consulta de API
- [x] Arquitectura MVVM con StateFlow y patrón Repository
- [x] Mínimo 4 pantallas: Home (lista), Detail (bottom sheet), Transaction (formulario), Exchange (adicional)
- [x] Diseño visual personalizado, tema oscuro inspirado en Monefy
---


## 🎓 Información académica

| Campo | Detalle |
|---|---|
| **Institución** | TECSUP — Instituto de Educación Superior Tecnológico Privado |
| **Curso** | Programación en Móviles |
| **Docente** | Juan León |
| **Temática** | Control de gastos e ingresos personales |
| **Entrega** | Parte 1 — Aplicación local con arquitectura MVVM |