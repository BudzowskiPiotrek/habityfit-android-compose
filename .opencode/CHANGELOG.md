# Historial de Cambios

## 2026-12-01 — Eliminación de logs sensibles

- **Fecha:** 2026-12-01
- **Descripción:** Se eliminaron los logs que exponían datos en release: la URL de imagen de ejercicio en `FeedEventCard`, el ID de ejercicio en `RoutineRepositoryImpl.updateExerciseConfiguration` y un `Log.e` comentado en `MainViewModel`. Se añadió a `proguard-rules.pro` la regla `-assumenosideeffects` para `android.util.Log`, de modo que R8 elimine cualquier llamada a `Log.v/d/i/w/e/wtf/println` en builds de release como defensa en profundidad. El `HttpLoggingInterceptor` de `NetworkModule` se mantiene intacto y desactivado por decisión explícita del usuario.
- **Motivo:** Evitar que URLs, identificadores, tokens o datos de usuario acaben en logcat en builds de release.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/feed/presentation/ui/components/FeedEventCard.kt`, `app/src/main/java/com/piodev/habityfit/features/routine/data/repository/RoutineRepositoryImpl.kt`, `app/src/main/java/com/piodev/habityfit/presentation/MainViewModel.kt` y `app/proguard-rules.pro`.
- **Verificación:** Validado por el usuario; no quedan referencias a `Log.*` en el código Kotlin.

## 2026-12-01 — Eliminación de `PASSWORD_HASH`

- **Fecha:** 2026-12-01
- **Descripción:** Se eliminó la columna `PASSWORD_HASH` de `UserEntity` y los parámetros `passwordHash` de los mappers `User.toEntity` y `UserDto.toEntity`. Se incrementó la versión de Room a 5 y se añadió `MIGRATION_4_5`, que recrea la tabla `USERS` sin la columna conservando el resto de campos y registros.
- **Motivo:** El cliente no debe almacenar hashes de contraseña; esos campos solo se rellenaban con `null`/`""`.
- **Archivos afectados:** `core/database/src/main/java/com/piodev/database/entities/UserEntity.kt`, `core/data/src/main/java/com/piodev/data/mapper/UserMappers.kt`, `core/database/src/main/java/com/piodev/database/AppDatabase.kt`, `core/database/src/main/java/com/piodev/database/di/DatabaseModule.kt` y `.opencode/ARCHITECTURE.md`.
- **Verificación:** Validado por el usuario; no quedan referencias a `passwordHash` en código.

## 2026-11-30 — Eliminación de `TOKEN_APP`

- **Fecha:** 2026-11-30
- **Descripción:** Se eliminó la constante `TOKEN_APP`, que ya no se utilizaba tras retirar el token del registro. Se quitó `const val TOKEN_APP` de `LimitsConfig`, el `buildConfigField("TOKEN_APP", ...)` de Gradle y las referencias del README (clave de `local.properties` y fila de la tabla).
- **Motivo:** Reducir superficie y evitar manejar un secreto innecesario en el cliente.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/core/config/LimitsConfig.kt`, `app/build.gradle.kts`, `README.md` y `.opencode/CHANGELOG.md`.
- **Verificación:** Validado por el usuario; no quedan referencias activas a `TOKEN_APP` en código, Gradle ni documentación (solo menciones históricas).

## 2026-11-30 — Unificación de modelos y mappers en `:core:data`

- **Fecha:** 2026-11-30
- **Descripción:** Se completó la unificación de los modelos de dominio y mappers duplicados entre `:core:data` y los features. Se migraron a `:core:data` los modelos de `User`, `FeedEvent`, `Exercise`/`MuscleGroup`, `BodyMeasurement`, `Routine`/`RoutineExercise`/`RoutineRequest` y `WorkoutSession`/`WorkoutExercise`/`ExerciseSet`, eliminando los modelos y mappers duplicados de auth, community, feed, exercises, measurements, routine y workout. Se añadieron los mappers de relaciones en core (`ExerciseWithMuscleGroups`, `RoutineWithExercises`, `RoutineRequestWithDetails`, `WorkoutSessionWithExercises` y `WorkoutExerciseWithDetails`), se conservaron IDs, fechas y `SYNC_STATUS`, y se actualizaron imports, tipos y smart casts afectados. `GraphicsMapper` se mantuvo en su ubicación por contener lógica de UI.
- **Motivo:** Eliminar la deuda técnica de mappers y modelos duplicados, dejando una única fuente de verdad por transformación y un único modelo de dominio compartido entre features.
- **Archivos afectados:** `core/data/src/main/java/com/piodev/data/mapper/*`, `core/data/src/main/java/com/piodev/data/model/*`, modelos y mappers de `features/auth`, `features/community`, `features/feed`, `features/exercises`, `features/measurements`, `features/routine` y `features/workout`, repositorios e interfaces que los consumen, `app/src/main/java/com/piodev/habityfit/features/workout/data/repository/WorkoutRepositoryImpl.
- **Verificación:** Implementación completada en 6 fases. Las 6 fases fueron subidas y validadas por el usuario.

## 2026-11-27 — Preparación del repositorio para publicación y auditoría de seguridad

- **Fecha:** 2026-11-27
- **Descripción:** Preparación del repositorio para hacerse público: README reescrito y actualizado, capturas de la app añadidas en `.dock/`, licencia Apache-2.0 y badges. Se realizó una revisión de secretos en el árbol y en todo el historial (sin hallazgos) y una auditoría de seguridad. Se registraron en `TASK.md` las tareas aprobadas: unificar mappers duplicados, cifrar Room, eliminar restos de `TOKEN_APP`, eliminar `PASSWORD_HASH` y añadir tests.
- **Motivo:** Publicar el cliente Android con documentación y licencia correctas, y dejar planificadas las mejoras de seguridad y deuda técnica detectadas.
- **Archivos afectados:** `README.md`, `LICENSE`, `.dock/1784625201453.jpg`, `.dock/1784625203852.jpg`, `.opencode/TASK.md`, `.opencode/CHANGELOG.md`.
- **Verificación:** Revisión de los ficheros trackeados y del historial de git sin secretos; `local.properties` nunca versionado. Licencia Apache-2.0 oficial añadida.

## 2026-11-15 — Inicialización del entorno de agente

- **Fecha:** 2026-11-15
- **Descripción:** Creación de `.opencode/TASK.md`, `.opencode/AGENTS.md`, `.opencode/ARCHITECTURE.md` y `.opencode/CHANGELOG.md`; documentación de la arquitectura real del proyecto.
- **Motivo:** Inicializar el entorno de trabajo del agente con reglas, gestión de tareas y referencia arquitectónica.
- **Archivos afectados:** `.opencode/TASK.md`, `.opencode/AGENTS.md`, `.opencode/ARCHITECTURE.md`, `.opencode/CHANGELOG.md`.
- **Verificación:** Comprobación de existencia de los archivos y contraste de `ARCHITECTURE.md` con `settings.gradle.kts`, `gradle/libs.versions.toml`, los `build.gradle.kts` y el árbol de código fuente. `opencode.json` validado como JSON.
