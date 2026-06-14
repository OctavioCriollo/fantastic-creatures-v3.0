# Mythica — Android

App Android nativa que **despierta una criatura mágica única** a partir del nombre y la fecha de
nacimiento de un niño (numerología → genoma → imagen + ficha) y genera **cuentos cortos ilustrados**
protagonizados por ella, que el niño puede **leer o escuchar**. Es el rediseño moderno del proyecto
`fantastic-creatures-v3.0` (ver `../ANALISIS_Y_REDISENO.md` y `PLAN_MAESTRO.md`).

## Características

- **Generación personalizada** basada en un motor de numerología determinista (el "genoma").
- **Cuentos ilustrados** con varios temas por criatura (aventura, amistad, valentía, dormir…).
- **Lectura en voz alta (TTS)** para niños que aún no leen.
- **Bilingüe ES/EN**, conmutable dentro de la app.
- **Offline-first**: la colección vive en el dispositivo (Room) y **nunca se borra**.
- **IA opcional**: historias con Claude e imágenes con OpenAI cuando hay claves; si no, generación
  procedural + retrato de "sigilo" determinista, gratis y sin red.

## Arquitectura

Clean Architecture + MVVM. `ui (Compose)` → `domain (Kotlin puro)` ← `data (Room + Claude + OpenAI + procedural)`.
El dominio no conoce Android ni proveedores de IA: todo entra por interfaces (`CreatureNarrator`,
`TaleNarrator`, `CreatureArtist`, repositorios), lo que permite cambiar de proveedor sin tocar la lógica.

```
app/src/main/java/com/mythica/creatures/
├── core/            numerología (corazón) + Language
├── domain/          model · repository · generation · usecase
├── data/            local (Room) · remote (Claude, OpenAI) · generation (procedural) · repository
├── di/              Hilt (Network, Database, Bindings)
└── ui/              theme · navigation · components · screens (onboarding, create, creature, reader, collection)
```

## Stack

Kotlin 2.1 · Jetpack Compose + Material 3 · Hilt · Room · Retrofit/OkHttp · kotlinx.serialization ·
Coil · DataStore · Coroutines/Flow · TextToSpeech nativo.

## Configuración

Las claves de IA son **opcionales** (la app funciona sin ellas). Para habilitarlas, en
`gradle.properties`:

```
ANTHROPIC_API_KEY=sk-ant-...   # historias y cuentos (Claude)
OPENAI_API_KEY=sk-...          # imágenes (DALL·E 3)
```

## Compilar

Abrir la carpeta `android/` en Android Studio (Ladybug+) y ejecutar, o por línea de comandos con
Gradle 8.11+:

```
gradle :app:assembleDebug      # genera el APK de depuración
gradle :app:testDebugUnitTest  # ejecuta los tests (incluye NumerologyTest)
```

> Nota: el `gradle-wrapper.jar` binario no se incluye en el repo; usa Android Studio o un Gradle
> local (`gradle wrapper` para regenerar el wrapper).

## Qué se reparó del original

- El backend original ejecutaba `drop_all()` en cada arranque (borraba toda la colección). Aquí la
  persistencia es offline-first y permanente.
- El QR era un chiste (`"No escanees mis secretos"`); aquí el certificado usa el **sigilo** real.
- La numerología se calculaba y se descartaba; aquí **determina** elemento, arquetipo y rareza.
- La IA se gastaba antes de pagar; aquí la generación procedural es gratis y la IA es enriquecimiento.
- Los modelos `Book`/`Scene` nunca se implementaron; aquí son los **cuentos** (`Tale`/`TalePage`).
