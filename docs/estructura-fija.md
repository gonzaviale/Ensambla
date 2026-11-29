# Estructura fija del negocio

Actualizado: 2026-11-20

## Para qué sirve

Cada negocio de la cuenta es un `Sistema` (un `proyecto` en el backend) con secciones, y cada sección es un bloque con
columnas. Caja, Objetivos, Avisos y Mi negocio no buscan una sección por su nombre: buscan **secciones de cierto tipo**
y leen sus **columnas por clave** (`quantity`, `price`, `product`…). Si alguien quita una de esas columnas o cambia su
tipo de dato, esas pantallas dejan de funcionar.

Por eso hay una estructura mínima que **no se puede quitar, renombrar ni cambiar**. Todo lo demás es libre: la persona puede
crear las secciones y columnas que quiera, y esas siguen siendo editables y borrables.

Esta tabla es la **única fuente**. El backend la implementa en `domain/model/bloque` (`TipoBloque`, `ColumnasFijas`,
`EstructuraFija`, `ProteccionDeEstructura`) y la pantalla la refleja con las marcas `delSistema`, `eliminable` y
`tipoBloqueado` que le manda el servidor. El backend es la defensa final; la pantalla solo mejora la experiencia.

## Secciones obligatorias

Todo negocio tiene **al menos una** sección de cada uno de estos tipos: **Stock** (`inventory`), **Ventas**
(`sales`), **Clientes** (`clients`), **Gastos** (`expenses`) y **Entradas** (`entries`). Si hay más de una del mismo tipo, las extra se pueden
borrar; la última no. No se les puede cambiar el tipo. El nombre, el color y el ancho sí se pueden cambiar.

Salidas, Pedidos, Formulario, Nota y Resumen no son obligatorias. Salidas, si existe, lleva columnas fijas.

Lo que se suma al stock desde WhatsApp queda anotado como una fila de Entradas (si el negocio todavía no tiene esa
sección, se completa la estructura antes de guardar).

### Con qué arranca un producto nuevo

Si nadie dice otra cosa, un producto nuevo arranca con **Cantidad 0** (cuando llega de una foto, de WhatsApp o de un
vínculo nuevo) y con **Controlar stock** marcado.

## Columnas fijas por tipo de sección

Fuente: lecturas del código al 2026-11-19 (backend: `CobrarVenta`, `MovimientoDeStock`, `PanelNegocio`,
`ResumenNegocio`, `ReglaStockBajo`, `MedidorMiniObjetivo`, `ComoVieneElNegocio`, `CodigosInventario`).

| Tipo | Clave | Nombre inicial | Tipo de dato | Obligatoria | Para qué la necesita Ensambla |
|---|---|---|---|---|---|
| Stock | `name` | Producto | texto | sí | identificar cada producto |
| | `quantity` | Cantidad | número | sí | controlar el stock y descontarlo en Caja |
| | `price` | Precio | moneda | no | cobrar en Caja y calcular la ganancia |
| | `cost` | Costo | moneda | no | calcular la ganancia de Objetivos y Mi negocio |
| | `minimum` | Stock mínimo | número | no | avisar cuando queda poco stock |
| | `barcode` | Código de barras | texto | no | escanear productos |
| | `saleMode` | Venta por | lista: unidad, peso | no | elegir si Caja vende por unidad o por peso |
| | `favorite` | Favorito en caja | sí/no | no | mostrar los favoritos en Caja |
| | `stockControl` | Controlar stock | sí/no | no | decidir si Caja descuenta el stock |
| Ventas | `product` | Producto | conexión a una sección Stock | sí | saber qué producto se vendió |
| | `quantity` | Cantidad | número | sí | descontar el stock y medir las ventas |
| | `price` | Precio | moneda | no | calcular lo vendido |
| | `date` | Fecha | fecha | no | ubicar cada venta en el período |
| | `customer` | Cliente | texto, o conexión a una sección Clientes | no | registrar a quién se fió |
| | `credit` | Fiado | sí/no | no | calcular lo que te deben |
| Clientes | `name` | Nombre | texto | sí | identificar a cada cliente en Caja |
| Gastos | `name` | Concepto | texto | sí | identificar cada gasto |
| | `date` | Fecha | fecha | no | ubicar cada gasto en el período |
| | `total` | Importe | moneda | sí | calcular costos y ganancia |
| | `category` | Categoría | lista (conserva «Mercadería») | no | separar la mercadería de los otros gastos |
| Entradas y Salidas | `product` | Producto | conexión a una sección Stock | sí | mover el stock del producto |
| | `quantity` | Cantidad | número | sí | sumar o restar unidades |
| Entradas | `date` | Fecha | fecha | no | ubicar cada ingreso en el tiempo |

### Lo que la auditoría ajustó respecto del plan

- `phone` de Clientes **no es fija**: Caja solo lo muestra y lo usa en la búsqueda; si falta, nada se rompe.
- `date` de Salidas **no es fija**: `MovimientoDeStock` solo lee `product` y `quantity`. La de Entradas sí lo es:
  la escribe la carga por WhatsApp.
- `customer` de Ventas admite **texto o conexión**: `CobrarVenta` guarda el nombre si no hay conexión y el id si la hay.
- El mínimo de `quantity` no es parte del contrato: Caja lo cambia a 0,001 para vender por peso.

## Reglas

Se compara el sistema guardado con el propuesto. Las columnas se identifican por su **clave dentro de la sección**. Una columna fija conserva el nombre con el que se guardó: el nombre solo se puede cambiar en las columnas propias.

| Regla | Qué se rechaza (HTTP 409 con el motivo) | Qué se permite |
|---|---|---|
| E1 | Quitar la última sección de un tipo obligatorio | Quitar una sección extra del mismo tipo |
| E2 | Cambiar el tipo de una sección que lleva columnas fijas | Cambiarle el nombre, el color, el ancho o la pestaña |
| E3 | Quitar una columna fija | Quitar columnas propias |
| E4 | Cambiar el tipo de dato de una columna fija | Cambiarle el orden |
| E4b | Cambiarle el nombre a una columna fija | — |
| E5 | Cambiar el destino de una conexión fija a una sección de otro tipo | — |
| E6 | Dejar de pedir un dato que el contrato exige, o quitar «Mercadería» de la categoría | Agregar opciones a las listas |

Lo que **nunca existió** no se rechaza: se **completa**. Lo que **existía y ahora falta o cambió** se rechaza.

### Completar (negocios nuevos y viejos)

`EstructuraFija.completar` se aplica al guardar, al abrir un negocio y al crear uno nuevo:

1. Si falta una sección obligatoria, se agrega en la primera pestaña con su nombre inicial.
2. Si falta una columna fija en una sección de su tipo, se agrega al final.
3. Si la columna existe con el tipo correcto pero sin cumplir lo demás (no es obligatoria, le faltan opciones), se
   **ajusta en el lugar**: no se pierden datos.
4. Si la columna existe con **otro tipo de dato** (por ejemplo `price` como texto), se **conserva con sus datos** como
   `price_anterior` y nombre «Precio (anterior)», y se agrega la columna correcta. Nunca se cambia el tipo de una
   columna con datos.

Las secciones nuevas se agregan sin filas; agregar una columna no escribe valores en las filas que ya existían.

Una columna propia que quiera usar una clave reservada también se aparta (punto 4): la pantalla tiene que evitar
generar esas claves al crear una columna (ver la lista de claves reservadas en la pantalla).

## Qué informa el servidor a la pantalla

Cada columna de la respuesta de `GET /api/sistemas` trae `system: true` si es una de las fijas de su tipo de sección, y
cada sección trae `removable` (si se puede quitar: no lo es la última de un tipo obligatorio) y `typeLocked` (si lleva
columnas fijas y por eso no se le puede cambiar el tipo). Son campos solo de salida: al guardar se ignoran y el backend
los recalcula.

La pantalla no espera al servidor para bloquear: `lib/sistema/estructuraFija.ts` aplica la misma regla sobre el
catálogo (`CATALOG` marca con `system` las columnas fijas), así lo que la persona crea en el momento también queda
protegido. El catálogo de componentes que lee Sami (`ia/catalogo-componentes.json`) se genera desde el mismo catálogo con
`npm run catalogo:sami` y trae `fija` en cada columna y `obligatorioEnElNegocio` en cada componente.

## Dónde se hace cumplir

| Camino | Cómo |
|---|---|
| Guardar el negocio entero (`PUT /api/sistemas/{id}`) | `ProteccionDeEstructura.validar` rechaza con 409 y `EstructuraFija.completar` suma lo que falta |
| Abrir el negocio (`GET /api/sistemas`) | `ListarSistemas` completa y guarda lo que falte, una sola vez |
| Quitar una sección o una columna por su endpoint | `EliminarBloque` y `EliminarCampo` |
| Editar una columna por su endpoint | `EditarCampo` |
| Taller de Sami | `QuitarPieza`, `QuitarCampo` y `EditarCampo` del taller no quitan, renombran ni cambian lo fijo, y la acción de la pantalla vuelve a comprobarlo |
| Taller de Sami, armado desde cero | la primera propuesta suma, vacías, las secciones obligatorias que Sami no armó (`completarLasSeccionesObligatorias`), cada una con sus columnas fijas del catálogo, y el tablero no deja quitar la última de cada tipo |
| Editor | las acciones de `stores/accionesDelEditor.ts` y `lib/sistema/acciones`, y los botones deshabilitados con su motivo |

La creación desde una plantilla (`CrearProyectoDesdeSami`, `CrearProyectoDesdePlantilla`) no cambia: el negocio nace con
las secciones de la plantilla y se completa la primera vez que se abre. Un negocio creado en blanco desde la pantalla se
completa al guardarse.

Con las columnas fijas, una sección de Stock arranca con 9 columnas, así que el tope de columnas por pieza que usa el
taller de Sami pasó de 12 a 16.
