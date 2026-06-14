# Plan Maestro — **Mythica**: criaturas mágicas + cuentos para niños (App Android)

> Documento de definición ANTES de construir. Aquí se fija el qué, el porqué, la arquitectura,
> las tecnologías, los parámetros y las fases. Nada se construye hasta validar esto.

---

## 0. Resumen ejecutivo (una frase)

**Mythica** es una app Android que, a partir del nombre y la fecha de nacimiento de un niño,
**despierta una criatura mágica única** (numerología → genoma → imagen + ficha) y, sobre esa
criatura, **genera un cuento corto ilustrado** que el niño puede **leer o escuchar** — y guardar
para siempre en su colección, sin conexión y sin pagar para que nazca.

---

## 1. Concepto y alcance (qué es y qué NO es)

### Lo que SÍ es
1. **Generador de criaturas personalizadas** (el ADN del proyecto original, reparado).
2. **Generador de cuentos cortos** por criatura — *tu nueva idea, ahora pilar central*. Cada
   criatura protagoniza una pequeña aventura/situación: 4–8 "páginas", cada una con un párrafo
   simple (2–8 años) y una ilustración.
3. **Lector infantil**: páginas grandes, tipografía amable, pasar página, y **leer en voz alta**
   (Text-to-Speech) para los que aún no leen.
4. **Colección permanente offline**: la criatura y su cuento viven en el dispositivo, para siempre.

### Lo que NO es (en la v1)
- No es una red social ni multiusuario en la nube.
- No incluye pasarela de pago todavía (el original tenía Stripe; lo dejamos como fase posterior
  para no bloquear la experiencia ni filtrar costos — ver §8).
- No depende de un backend propio: la app es autónoma; la IA es un enriquecimiento opcional.

### Por qué este giro encaja con el ADN
El repo original ya modelaba `Book` (1 libro = 20 escenas) y `Scene` (párrafo + imagen) pero
**nunca los implementó**. Tu idea del cuento **completa la visión latente** del proyecto: la
criatura no es una estampita, es el **personaje de su propio cuento**.

---

## 2. Experiencia de usuario (flujo completo)

```
1. Bienvenida (onboarding)         → "Cada persona tiene una criatura en su destino."
2. Ritual de invocación            → nombre + fecha de nacimiento + deseo ("un dragón amable…")
3. Cálculo del genoma (numerología)→ elemento, arquetipo, rareza, poder, sigilo único
4. Revelación de la criatura       → imagen + nombre + historia + habilidades + nº de acuñación
5. "Crear su cuento"               → genera un cuento corto ilustrado protagonizado por ella
6. Lector del cuento               → páginas grandes, pasar página, botón "léemelo" (TTS)
7. Colección                       → todas las criaturas y sus cuentos, guardados offline
8. Detalle / Certificado           → ficha + QR verificable (sigilo)
```

Principio rector: **el niño siempre obtiene una criatura y un cuento reales**, con o sin internet,
con o sin clave de IA. La IA mejora la calidad; nunca es un muro.

---

## 3. Arquitectura del software

**Patrón:** Clean Architecture + MVVM, una sola app modular por paquetes (sin sobre-ingeniería de
multi-módulo Gradle en v1).

```
┌──────────────────────────── UI (Jetpack Compose, Material 3) ────────────────────────────┐
│  Screens: Onboarding · Invocación · Revelación · Lector de cuento · Colección · Detalle    │
│  ViewModels (StateFlow) — sin lógica de negocio, solo estado de pantalla                   │
└───────────────────────────────────────┬───────────────────────────────────────────────────┘
                                         │ llama a
┌────────────────────────────────── DOMAIN (puro Kotlin) ──────────────────────────────────┐
│  Modelos: Creature, Genome, Tale, TalePage, InvocationRequest                              │
│  UseCases: BuildGenome · GenerateCreature · GenerateTale · ObserveCollection · DeleteCreature│
│  Interfaces: CreatureRepository · TaleRepository · CreatureNarrator · TaleNarrator · Artist │
└───────────────────────────────────────┬───────────────────────────────────────────────────┘
                                         │ implementado por
┌─────────────────────────────────────── DATA ─────────────────────────────────────────────┐
│  local (Room, FUENTE DE VERDAD): entities, DAOs, DB, converters, mappers                   │
│  remote (Claude Messages API): narrador de criaturas + narrador de cuentos                 │
│  generation (procedural, offline): narrador determinista + arte de sigilo                  │
│  core/numerology: el motor determinista (el corazón)                                       │
└───────────────────────────────────────────────────────────────────────────────────────────┘
```

**Regla de dependencias:** UI → Domain ← Data. El dominio **no conoce** Android, Room, ni
Anthropic. Cambiar de proveedor de IA o de base de datos no toca el dominio.

---

## 4. Stack tecnológico (y por qué)

| Capa | Tecnología | Por qué |
|---|---|---|
| Lenguaje | **Kotlin 2.1** | Estándar moderno de Android, null-safety, coroutines. |
| UI | **Jetpack Compose + Material 3** | UI declarativa, theming dinámico por elemento, menos código. |
| Async | **Coroutines + Flow** | Concurrencia estructurada; streams reactivos para la colección. |
| DI | **Hilt (Dagger)** | Inyección estándar, testeable, escalable. |
| Persistencia | **Room** | SQLite tipado, offline-first, migraciones (nunca `drop_all`). |
| Red | **Retrofit + OkHttp + kotlinx.serialization** | Cliente HTTP robusto para la API de Claude. |
| IA texto | **Claude (Anthropic Messages API)** | Historias cálidas y seguras para niños; modelo `claude-sonnet-4-6`. |
| IA imagen | **Interfaz `CreatureArtist`** (pluggable) + **arte procedural de sigilo** por defecto | Sin dependencia dura; coste cero offline; se puede enchufar un proveedor real luego. |
| Imágenes | **Coil** | Carga eficiente de imágenes en Compose. |
| Voz | **Android TextToSpeech** (nativo) | "Léemelo" para niños que no leen; sin red. |
| Prefs | **DataStore** | Preferencias (tema, voz, idioma). |
| Tests | **JUnit + coroutines-test** | El motor de numerología y los use cases son 100% testeables. |

**Parámetros clave fijados:**
- `minSdk = 26` (Android 8.0, cubre ~95% de dispositivos), `targetSdk = 35`.
- Idioma de contenido: **español** (público objetivo); arquitectura lista para i18n.
- Modelo IA: `claude-sonnet-4-6`, `max_tokens` 1024 (criatura) / 1536 (cuento), respuesta en JSON.
- Cuento: **6 páginas** por defecto (configurable 4–8), ≤ 60 palabras por página.
- Clave de IA: se lee de `gradle.properties` → `BuildConfig`; **nunca** hardcodeada; opcional.

---

## 5. Modelo de datos (dominio y Room)

```
Creature
 ├─ id, ownerName, ownerBirthDate, name, species, story, abilities[], personality
 ├─ Genome { lifeNumber, nameNumber, element, archetype, rarity, powerTier, sigil, seed }
 ├─ mintNumber (acuñación local, sin condición de carrera)
 ├─ imagePrompt, imageUrl?, aiEnriched, createdAt

Tale (cuento)                      ← NUEVO, tu idea
 ├─ id, creatureId (FK), title, theme (aventura/amistad/valentía/…), createdAt, aiEnriched
 └─ pages: List<TalePage>
        TalePage { index, text (≤60 palabras), illustrationPrompt, illustrationUrl? }
```

Equivalencia con el original: `Tale` ≈ `Book`, `TalePage` ≈ `Scene`. Reparamos su visión.

---

## 6. Pipeline de generación (cómo se crea todo)

### 6.1 Criatura
1. `BuildGenome(request)` → numerología determinista → `Genome`.
2. `GenerateCreature`:
   - si hay clave IA → `ClaudeNarrator` (historia rica, respeta el genoma);
   - si falla o no hay clave → `ProceduralNarrator` (determinista, offline, gratis).
   - `CreatureArtist.render()` → imagen (o `null` → la UI dibuja el **retrato de sigilo**).
   - asigna `mintNumber`, persiste en Room.

### 6.2 Cuento (NUEVO)
1. `GenerateTale(creature, theme)`:
   - construye un prompt con la criatura + su genoma + el tema elegido;
   - `ClaudeTaleNarrator` devuelve JSON con N páginas (texto + prompt de ilustración);
   - fallback procedural: plantillas por elemento/arquetipo (cuento simple pero coherente);
   - cada página puede ilustrarse con el `Artist` o reutilizar el retrato de la criatura.
   - persiste el `Tale` + páginas en Room, ligado a la criatura.

**Seguridad infantil:** el system-prompt de Claude exige tono suave, sin miedo, sin violencia,
final feliz, vocabulario 2–8 años. (Filtro de contenido en §8.)

---

## 7. Pantallas (UI) y componentes

1. **Onboarding** — marca, propuesta, botón "Comenzar el ritual".
2. **Invocación** — formulario (nombre, fecha con date-picker, deseo) + animación de ritual.
3. **Revelación** — retrato (sigilo o imagen), nombre, rareza, elemento, historia, habilidades,
   número de acuñación; botones "Guardar" y **"Crear su cuento"**.
4. **Lector de cuento** — pager horizontal de páginas, ilustración + texto grande, botón
   **"Léemelo"** (TTS), indicador de página.
5. **Colección** — grid de criaturas (con su rareza/elemento), acceso a cada cuento.
6. **Detalle / Certificado** — ficha completa + **QR** que codifica el sigilo (verificable, no un
   chiste como el original).

Componentes reutilizables: `SigilArt` (canvas determinista por genoma), `RarityBadge`,
`ElementChip`, `CreatureCard`, `StoryPage`.

---

## 8. Roadmap por fases (entregables claros)

| Fase | Contenido | Estado |
|---|---|---|
| **F0 — Cimientos** | Gradle, version catalog, Hilt, Room, tema Material 3 | Base ya esbozada |
| **F1 — Corazón** | Motor de numerología + genoma + tests | Esbozado |
| **F2 — Criatura** | Generación procedural + Claude + persistencia + revelación | En diseño |
| **F3 — Cuento** | `Tale`/`TalePage`, `GenerateTale`, lector + TTS | **Nuevo, a diseñar** |
| **F4 — Colección/Detalle** | Grid, detalle, QR-certificado, arte de sigilo | A diseñar |
| **F5 — Pulido** | Animaciones, accesibilidad, i18n, filtros de contenido infantil | A diseñar |
| **F6 (futuro)** | Imagen IA real, sincronización en nube, monetización (acuñar premium) | Backlog |

---

## 9. Decisiones confirmadas (✅ validadas por el usuario, 2026-06-14)

1. **Imágenes → IA de imagen real desde la v1.** `CreatureArtist` se implementa contra un
   proveedor real de generación de imágenes (OpenAI Images, `dall-e-3`/`gpt-image-1`), respetando
   el prompt "solo apariencia física, sin texto". El arte procedural de sigilo queda como
   **fallback** automático cuando no hay clave o no hay red (robustez, nunca pantalla vacía).
2. **Cuentos → varios temas por criatura.** Cada criatura puede tener múltiples `Tale`, cada uno
   con un `theme` (aventura, amistad, valentía, descubrimiento, calma/dormir…). El niño elige tema
   y se genera un cuento nuevo ilustrado.
3. **Voz (TTS) → sí, en la v1.** Botón "Léemelo / Read to me" en el lector, con `TextToSpeech`
   nativo, resaltando la página leída. Voz en el idioma activo.
4. **Idioma → bilingüe ES/EN desde la v1.** UI localizada (`values/` + `values-en/`), contenido
   generado en el idioma activo (prompts de Claude y plantillas procedurales en ambos idiomas),
   y nombres de elemento/arquetipo/rareza con etiqueta por idioma. Preferencia guardada en DataStore.

### Implicaciones técnicas de las decisiones
- Nuevo proveedor: **OpenAI Images API** para imagen (clave `OPENAI_API_KEY` opcional en
  `gradle.properties`). Texto sigue en **Claude**. Dos claves independientes, ambas opcionales.
- `Language { ES, EN }` se propaga por los use cases y narradores; `SettingsRepository` (DataStore)
  guarda el idioma elegido.
- `Tale`/`TalePage` con relación 1-N a `Creature` (varios cuentos por criatura).

Construcción en orden F0 → F1 → F2 → F3 → F4 (TTS y bilingüe transversales).
