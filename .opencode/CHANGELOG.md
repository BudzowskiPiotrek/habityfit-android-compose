# Historial de Cambios

## 2026-01-01 — Graphics: líneas suavizadas, degradado, tooltip y geometría del gráfico en core/util

- **Fecha:** 2026-01-01
- **Descripción:** `ExerciseProgressChart` rediseña solo la capa visual sin tocar escalas, métricas, colores, datos ni ViewModel. Las líneas pasan de polilínea con puntos fijos en cada muestra a curvas Bézier mediante interpolación cúbica monotónica (Fritsch–Carlson): pasa por todas las muestras, es C1 y no sobrepasa los datos reales. Bajo cada curva se dibuja un degradado vertical del color de la serie que se desvanece hasta la línea base (alpha 0.22 con una serie, 0.13 con varias). Se eliminan los puntos fijos por muestra (solo queda halo + punto si la serie tiene una sola muestra). Al tocar o arrastrar horizontalmente aparece una guía vertical discontinua, un marcador con halo en el punto más cercano y un tooltip (nombre y color de ejercicio, valor con unidad según métrica y fecha)
- **Motivo:** Sustituir la gráfica actual por una más limpia e interactiva sin cambiar la lógica de negocio.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/graphics/presentation/ui/components/ExerciseProgressChart.kt`, `.opencode/CHANGELOG.md`. Nuevos: `app/src/main/java/com/piodev/habityfit/core/util/ChartPath.kt`, `app/src/test/java/com/piodev/habityfit/core/util/ChartPathTest.kt`.
- **Verificación:** Verificada por el usuario.

## 2026-01-01 — i18n: extracción de strings y errores localizables (tarea 7)

- **Fecha:** 2026-01-01
- **Descripción:** Se añade `UiText` (`StringResource`/`DynamicString`) con `asString()` composable, `AppException` y `toUiText()` en `core/util/UiText.kt`. Los mensajes de error de ViewModels y repositorios (`Login`, `Register`, `Friends`, `Settings`, `Measurements`, `Routine`, `Workout`, `ExerciseEdit`, `Informe`, `Graphics`, `RoutineRequest`, `AuthRepositoryImpl`, `FriendsRepositoryImpl`) pasan de literales en español a recursos `error_*` en `values/` (inglés) y `values-es/` (español); los estados de error usan `UiText?` y las pantallas lo resuelven con `asString()`. Se extraen los literales de UI restantes (`ContentError`, `SetEditorRow`, `WorkoutDetailCard`, `SettingsPickerHeight`, `MeasurementsMedicionItem`, `RMResultItem`, `RMFirstResultItem`, `RoutineSelectionItem`, `ExerciseDetailCard`) a recursos en ambos idiomas. Tests de `LoginViewModel` y `RegisterViewModel` actualizados.
- **Motivo:** Completar la localización de textos hardcodeados antes de seguir con las fases 2+.
- **Archivos afectados:** múltiples estados, ViewModels, repositorios, pantallas y componentes de `app`; `app/src/main/res/values/strings.xml`, `app/src/main/res/values-es/strings.xml`, `app/src/test/.../LoginViewModelTest.kt`, `RegisterViewModelTest.kt`, `.opencode/TASK.md`, `.opencode/CHANGELOG.md`. Nuevo: `app/src/main/java/com/piodev/habityfit/core/util/UiText.kt`.
- **Verificación:** Verificada por el usuario.

## 2026-12-31 — i18n fase 1: inglés por defecto y español según el idioma del sistema

- **Fecha:** 2026-12-31
- **Descripción:** `app/src/main/res/values-es/strings.xml` conserva los textos en español existentes y `app/src/main/res/values/strings.xml` pasa a ser la traducción inglesa con las mismas 257 claves y placeholders. El inglés queda como recurso por defecto y Android elige el idioma según el sistema, sin selector manual ni `setApplicationLocales`. Se añade `app/src/main/res/xml/locales_config.xml` (en, es) y `android:localeConfig` en el manifiesto para que el sistema conozca los idiomas soportados.
- **Archivos afectados:** `app/src/main/res/values/strings.xml`, `app/src/main/res/values-es/strings.xml`, `app/src/main/res/xml/locales_config.xml`, `app/src/main/AndroidManifest.xml`, `.opencode/TASK.md`, `.opencode/CHANGELOG.md`.
- **Verificación:** Claves y placeholders coinciden entre `values/` y `values-es/`. Verificada por el usuario.

## 2026-12-28 — Records: nº de ejercicio de la última sesión en la esquina de la card

- **Fecha:** 2026-12-28
- **Descripción:** En la parte superior de `RecordSlotCard`, la esquina derecha pasa de contener solo el badge de tendencia a una columna centrada horizontalmente con el badge (`▲/▼ 1RM X kg`, sin cambios) y, debajo, el texto blanco `Nº ejercicio` en estilo `bodySmall` (el mismo tamaño que el texto de la parte inferior de la card). Ese número corresponde al orden con el que el ejercicio se entrenó por última vez: se añadió `lastExerciseOrder` a `RecordExerciseStats` (por defecto `exerciseOrder`) y `toRecordStatsByExercise()` guarda el `workoutExercise.order` de la sesión más reciente en `LatestSessionBest` para asignarlo al estadístico. Las partes central e inferior de la card no cambian y la línea `Max real: … · Nº ejercicio` sigue usando `exerciseOrder` (el de la sesión del mejor 1RM). Nueva cadena `records_slot_last_exercise_order` (`%1$dº ejercicio`).
- **Motivo:** Mostrar de un vistazo en qué posición de la rutina se entrena actualmente el ejercicio, sin tocar el 1RM ni el máximo real ya existentes.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/record/data/model/RecordExerciseStats.kt`, `app/src/main/java/com/piodev/habityfit/features/record/data/mapper/RecordStatsMappers.kt`, `app/src/main/java/com/piodev/habityfit/features/record/presentation/ui/components/RecordSlotCard.kt`, `app/src/main/res/values/strings.xml`, `.opencode/CHANGELOG.md`.
- **Verificación:** Verificada por el usuario (tamaño de texto y centrado ajustados tras revisión).

## 2026-12-21 — Records: rediseño de card, estadísticas históricas y pulido visual

- **Fecha:** 2026-12-21
- **Descripción:** La grid de Records pasa a una columna y usa padding de `8.dp` alrededor y entre cards, ignorando el inset inferior duplicado del `Scaffold` para que la lista ocupe todo el alto hasta el menú. La card se rediseña con formato 16:9: GIF estático (primer frame, sin `GifDecoder`) como fondo anclado arriba, degradado de legibilidad y tres bloques con `SpaceBetween`: (1) nombre del ejercicio en una línea con `…` y badge de tendencia (`▲ 1RM X kg` verde neón sobre fondo verde oscuro o `▼ 1RM X kg` naranja neón sobre fondo naranja oscuro); (2) 1RM estimado histórico en grande (número blanco con resplandor y ` kg` verde neón más pequeño con resplandor); (3) `Max real: peso (reps) · Nº ejercicio`. Se añaden `RecordExerciseStats` y `RecordStatsMappers`, que calculan desde las sesiones del usuario el máximo 1RM estimado por ejercicio, la serie real que lo logró, su peso, reps, orden en la sesión y el 1RM de la última sesión para la tendencia. `RecordSlot` y su mapper se mueven a `:core:data` (`RecordMapper`, extensible a futuros challenges), actualizando repositorio y ViewModel. `RecordsViewModel` combina también `WorkoutRepository.getSessions`.
- **Motivo:** Mostrar en cada hueco el récord histórico real del ejercicio y su evolución reciente con una card legible y coherente con el diseño de la app.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/record/data/repository/RecordRepositoryImpl.kt`, `features/record/domain/repository/RecordRepository.kt`, `features/record/presentation/state/RecordsState.kt`, `features/record/presentation/viewmodel/RecordsViewModel.kt`, `features/record/presentation/ui/RecordsScreen.kt`, `features/record/presentation/ui/components/RecordSlotCard.kt`, `app/src/main/res/values/strings.xml`, `.opencode/CHANGELOG.md`. Nuevos: `features/record/data/model/RecordExerciseStats.kt`, `features/record/data/mapper/RecordStatsMappers.kt`, `features/record/presentation/ui/components/RecordExerciseBackground.kt`, `core/data/src/main/java/com/piodev/data/model/RecordSlot.kt`, `core/data/src/main/java/com/piodev/data/mapper/RecordMapper.kt`. Eliminados: `features/record/data/model/RecordSlot.kt`, `features/record/data/mapper/RecordSlotMappers.kt`.
- **Verificación:** Verificada por el usuario.

## 2026-12-18 — Feature `record` fase 1: pantalla Records con 6 huecos

- **Fecha:** 2026-12-18
- **Descripción:** Se añadió la opción Records (icono `EmojiEvents`, ruta `records`) en el menú de Perfil y el composable correspondiente en `AccountMenuScreen`. `RecordsScreen` pinta `LimitsConfig.MAX_RECORD_SLOTS` (6) huecos en grid 2×3 con `RecordSlotCard`: hueco vacío con `+` y hueco ocupado con nombre y GIF del ejercicio mediante `ExercisePatternViewer`. Al pulsar un hueco se abre `RecordExercisePicker` (`ModalBottomSheet` con `ExerciseSearchContent` reutilizado) y al seleccionar un ejercicio se persiste en `RECORD_SLOTS` por usuario; `RecordsViewModel` combina usuario actual, huecos, catálogo y búsqueda, excluyendo ejercicios ya asignados en otros huecos. Se crearon `RecordSlot` (modelo) y `RecordSlotMappers` en `features/record/data`, `RecordRepository`/`RecordRepositoryImpl` (revive/actualiza la fila existente o inserta con UUID, `SYNC_STATUS = PENDING`) y el bind en `RepositoryModule`. Sin cambios en Room, sync ni red.
- **Motivo:** Primera fase del feature Records: permitir asignar un ejercicio a cada hueco y mostrar su GIF.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/core/config/LimitsConfig.kt`, `app/src/main/java/com/piodev/habityfit/core/di/RepositoryModule.kt`, `app/src/main/java/com/piodev/habityfit/features/account/AccountScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/account/AccountMenuScreen.kt`, `app/src/main/res/values/strings.xml`, `.opencode/ARCHITECTURE.md`, `.opencode/TASK.md`, `.opencode/CHANGELOG.md`. Nuevos: `features/record/domain/repository/RecordRepository.kt`, `features/record/data/model/RecordSlot.kt`, `features/record/data/mapper/RecordSlotMappers.kt`, `features/record/data/repository/RecordRepositoryImpl.kt`, `features/record/presentation/state/RecordsState.kt`, `features/record/presentation/viewmodel/RecordsViewModel.kt`, `features/record/presentation/ui/RecordsScreen.kt`, `features/record/presentation/ui/components/RecordSlotCard.kt`, `RecordExercisePicker.kt`.
- **Verificación:** Verificada 1 fase por el usuario.

## 2026-12-18 — Tests de `RECORD_SLOTS`, `RECORD_GOALS` y migración 8→9

- **Fecha:** 2026-12-18
- **Descripción:** Se amplió `MigrationTest` con `migration8To9CreatesRecordTablesAndPreservesUsers` (parte de una BD v8 con `USERS`, ejecuta `MIGRATION_8_9`, comprueba tablas, columnas, índices, conservación de usuarios, inserción de hueco y meta `ONE_RM` con `COMPLETED_AT` nulo y rechazo de huecos duplicados por `USER_ID` + `SLOT_INDEX`). Se añadieron `RecordSlotDaoTest` y `RecordGoalDaoTest` con Room en memoria cubriendo filtrado por activos/borrados, orden, soft delete con `SYNC_STATUS = PENDING`, recuperación de huecos borrados, más de 5 metas por ejercicio, separación activas/historial con orden por `COMPLETED_AT DESC`, `markCompleted` sin sobrescribir la fila y aislamiento por usuario. Se añadió el round-trip de `RecordGoalType` (incluido `null`) en `ConvertersTest`.
- **Motivo:** Cubrir la migración 8→9, el comportamiento de ambos DAOs y los conversores introducidos en la tarea 12.
- **Archivos afectados:** `core/database/src/androidTest/java/com/piodev/database/MigrationTest.kt`, `core/database/src/test/java/com/piodev/database/converters/ConvertersTest.kt`, `.opencode/ARCHITECTURE.md`, `.opencode/TASK.md`, `.opencode/CHANGELOG.md`. Nuevos: `core/database/src/androidTest/java/com/piodev/database/dao/RecordSlotDaoTest.kt`, `core/database/src/androidTest/java/com/piodev/database/dao/RecordGoalDaoTest.kt`.
- **Verificación:** Verificado por el usuario.

## 2026-12-18 — Tablas Room `RECORD_SLOTS` y `RECORD_GOALS` y migración 8→9

- **Fecha:** 2026-12-18
- **Descripción:** Se añadieron a Room las entidades `RecordSlotEntity` (`RECORD_SLOTS`, FK a `USERS`, índice único `USER_ID` + `SLOT_INDEX`) y `RecordGoalEntity` (`RECORD_GOALS`, FK a `USERS`, índices `USER_ID` + `EXERCISE_ID` y `USER_ID` + `COMPLETED_AT`, sin restricción de 5 metas). Se creó el enum `RecordGoalType` (`ONE_RM`, `REPS`) y su conversor en `Converters`. Se añadieron `RecordSlotDao` (consulta de huecos activos ordenados, búsqueda por id y por usuario/índice incluyendo borrados, soft delete con `PENDING`) y `RecordGoalDao` (metas activas, historial ordenado por `COMPLETED_AT DESC`, meta activa por ejercicio, `markCompleted` sin borrar la fila, soft delete). `MIGRATION_8_9` crea ambas tablas e índices y se registra en `DatabaseMigrations.ALL`; `AppDatabase` sube a versión 9 y registra entidades y DAOs; `DatabaseModule` provee ambos DAOs. Sin cambios en sync ni red.
- **Motivo:** Persistir localmente los huecos actuales de récord y el historial de metas como base de las tareas 13–15.
- **Archivos afectados:** `core/database/src/main/java/com/piodev/database/AppDatabase.kt`, `core/database/src/main/java/com/piodev/database/converters/Converters.kt`, `core/database/src/main/java/com/piodev/database/di/DatabaseModule.kt`, `core/database/src/main/java/com/piodev/database/migrations/DatabaseMigrations.kt`. Nuevos: `core/database/src/main/java/com/piodev/database/entities/RecordSlotEntity.kt`, `RecordGoalEntity.kt`, `core/database/src/main/java/com/piodev/database/model/RecordGoalType.kt`, `core/database/src/main/java/com/piodev/database/dao/RecordSlotDao.kt`, `RecordGoalDao.kt`. Documentación: `.opencode/ARCHITECTURE.md`, `.opencode/TASK.md`, `.opencode/CHANGELOG.md`.
- **Verificación:** Verificado por el usuario.

## 2026-12-16 — El feed deja de recibir el ejercicio al crear sesión

- **Fecha:** 2026-12-16
- **Descripción:** `FeedRepository.createFeedEvent` y `FeedRepositoryImpl` ya no reciben `exerciseId`; el evento se crea con `exerciseId = null`. En `WorkoutRepositoryImpl` se eliminó la obtención de `firstExerciseId`, manteniendo la creación del evento `START_SESSION` solo cuando `routineWithEx.exercises.isNotEmpty()`. El modelo `FeedEvent`, la entidad Room y el DTO conservan `exerciseId: String?` para compatibilidad con datos existentes.
- **Motivo:** El feed no usa el id de ejercicio y el workout no debe pasar esa lógica.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/feed/domain/repository/FeedRepository.kt`, `app/src/main/java/com/piodev/habityfit/features/feed/data/repository/FeedRepositoryImpl.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/data/repository/WorkoutRepositoryImpl.kt`, `.opencode/TASK.md`, `.opencode/CHANGELOG.md`.
- **Verificación:** Verificado por el usuario.

## 2026-12-16 — Push silencioso al terminar una sesión

- **Fecha:** 2026-12-16
- **Descripción:** Al pulsar terminar sesión en la card de entrenamiento, `WorkoutViewModel.updateWorkoutDuration` guarda la duración y, si `NetworkHelper.hasInternet()` indica que hay red, llama en segundo plano a `SyncRepository.pushLocalChanges()` dentro de `try/catch`. Si no hay internet no se intenta subir; si la petición falla, la excepción se captura y los datos permanecen `PENDING` para el próximo `syncAll`. No se muestra ningún aviso ni cambia la UI. Se añadieron pruebas unitarias en `WorkoutViewModelTest` para los tres casos: con red, sin red y fallo del push.
- **Motivo:** Subir el resultado del entreno al terminarlo sin que el usuario tenga que esperar ni recibir errores cuando está offline.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/workout/presentation/viewmodel/WorkoutViewModel.kt`, `app/src/test/java/com/piodev/habityfit/features/workout/presentation/viewmodel/WorkoutViewModelTest.kt`, `.opencode/TASK.md`, `.opencode/CHANGELOG.md`.
- **Verificación:** Verificado por el usuario.

## 2026-12-16 — Rediseño completo de la feature feed

- **Fecha:** 2026-12-16
- **Descripción:** El feed quedó dividido en tres bloques de fecha (`Hoy`, `Ayer`, `Anteriores` de 2 a 10 días) mediante `FeedDayBlock`, `FeedDaySection` y `buildFeedSections`; los bloques vacíos no se pintan y dentro de cada uno el orden es fijo: `GENERAL` → `START_SESSION` → `NEW_RECORD` → `CHALLENGE_WIN`. `GENERAL` no se agrupa: cada evento usa `FeedGeneralCard` (foto 2:1 + mensaje justificado con enlace «Pulsa Aquí» si hay URL, lógica ahora privada en la card). Los eventos de sesión se agrupan en `FeedSessionCard`: franja de foto de 70 dp, título que cuenta personas distintas («🏋️ Han entrenado hoy/ayer · N»), filas con inicial en círculo, primer nombre del usuario, actividad y hora, sesión «Sesión N de la semana», máximo 3 filas visibles (`LimitsConfig.FEED_MAX_VISIBLE_ROWS`) y «Ver N más ▾»/«Ver menos ▴». `NEW_RECORD` y `CHALLENGE_WIN` tienen cards propias (`FeedNewRecordCard`, `FeedChallengeWinCard`) que por ahora solo muestran la franja de foto. `FeedCardScaffold` centraliza la card y la imagen; `FeedSessionRow` pinta las filas. El dedupe usa la clave `eventType|userId|sesión|día`, por lo que no cruza tipos. En datos, los eventos `START_SESSION` ya no guardan una frase: `customText` almacena solo la actividad (`Full Body`, `Tren Inferior`, `Tren Superior`, `Core`, `Cardio`) y `metricValue` el número de sesión; el nombre se obtiene de `USERS` (primer token) mediante `FeedEventWithUser` y `getVisibleFeedEventsWithUser`, y `parseSessionInfo` ya no tiene lógica legacy. La clasificación del foco de sesión se extrajo a `SessionMuscleFocusClassifier`: `LOWER` (incluye Lumbar), `UPPER`, `NEUTRAL` (Antebrazos, Abdominales y desconocidos), de modo que los grupos comodín no convierten un día de pierna en Full Body. Se renombraron componentes a `FeedHeader` y `FeedImage` y se eliminaron `HeaderSection`, `FeedEventImage`, `FeedEventCard`, `FeedEventMessage`, `FeedEventGroup`, `FeedEventGroupCard` y sus archivos de modelos pequeños, unificados en `FeedState.kt`.
- **Motivo:** Hacer el feed más limpio y legible, separar la lógica de cada tipo de evento, evitar frases parseadas en `CUSTOM_TEXT`, agrupar entrenamientos por día y tipo y clasificar correctamente sesiones con grupos neutros.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/feed/presentation/state/FeedState.kt`, `FeedSessionInfo.kt` (nuevo), `FeedSectionsBuilder.kt` (nuevo), `FeedViewModel.kt`, `FeedScreen.kt`, `ui/components/FeedCardScaffold.kt` (nuevo), `FeedGeneralCard.kt` (nuevo), `FeedSessionCard.kt` (nuevo), `FeedNewRecordCard.kt` (nuevo), `FeedChallengeWinCard.kt` (nuevo), `FeedSessionRow.kt` (nuevo), `FeedImage.kt` (renombrado), `FeedHeader.kt` (renombrado), `features/feed/domain/repository/FeedRepository.kt`, `features/feed/data/repository/FeedRepositoryImpl.kt`, `features/workout/data/repository/WorkoutRepositoryImpl.kt`, `features/workout/domain/usecase/SessionMuscleFocusClassifier.kt` (nuevo), `core/data/src/main/java/com/piodev/data/model/FeedEvent.kt`, `core/database/src/main/java/com/piodev/database/model/FeedEventWithUser.kt` (nuevo), `core/database/src/main/java/com/piodev/database/dao/FeedEventDao.kt`, `core/config/LimitsConfig.kt`, `app/src/main/res/values/strings.xml`, `app/src/test/java/com/piodev/habityfit/features/feed/presentation/state/FeedSectionsBuilderTest.kt` (nuevo), `app/src/test/java/com/piodev/habityfit/features/workout/domain/usecase/SessionMuscleFocusClassifierTest.kt` (nuevo). Eliminados: `HeaderSection.kt`, `FeedEventImage.kt`, `FeedEventCard.kt`, `FeedEventMessage.kt`, `FeedEventGroup.kt`, `FeedEventGroupCard.kt`, `FeedDayBlock.kt`, `FeedDaySection.kt`, `FeedEventGroupTest.kt`.
- **Verificación:** Después de múltiples cambios y ajustes, verificado por el usuario.

## 2026-12-13 — Dependencias unificadas en el catálogo

- **Fecha:** 2026-12-13
- **Descripción:** Se eliminaron las declaraciones literales duplicadas de `:app`, `:core:network` y `:core:data`, y todas sus versiones pasaron a `gradle/libs.versions.toml`. `:core:network` dejó de declarar Moshi y `converter-moshi` a mano; ahora usa `libs.moshi.*` y `libs.retrofit.moshi` (Retrofit 2.11.0), y se añadió el alias `moshi-adapters`. En `:app` se retiró `lifecycle-runtime-compose:2.8.0` (queda el alias 2.10.0) y se movieron al catálogo Coil, Compose UI/Material3/iconos, Navigation Compose, Hilt Navigation Compose, lifecycle-viewmodel-ktx, MockK y `kotlinx-coroutines-test`. Se eliminó el alias duplicado de Compose Runtime `runtime` (1.11.2), conservando solo `androidx-runtime` (1.10.6). El plugin `org.jetbrains.kotlin.plugin.compose` pasó a `libs.plugins.kotlin.compose`.
- **Motivo:** Dejar el catálogo como única fuente de verdad y evitar una librería declarada dos veces con versiones distintas.
- **Archivos afectados:** `gradle/libs.versions.toml`, `app/build.gradle.kts`, `core/network/build.gradle.kts`, `core/data/build.gradle.kts`, `.opencode/ARCHITECTURE.md`, `.opencode/TASK.md`, `.opencode/CHANGELOG.md`.
- **Verificación:** Verificado por el usuario.

## 2026-12-12 — Carga asíncrona del avatar en `HeaderSection`

- **Fecha:** 2026-12-12
- **Descripción:** `HeaderSection` dejó de abrir y decodificar `dev.jpg` con `BitmapFactory.decodeStream` en cada recomposición y en el hilo principal. Ahora usa `SubcomposeAsyncImage` de Coil con el modelo `file:///android_asset/dev.jpg`, aprovechando su caché y decodificación fuera del hilo principal. El avatar se envuelve en un `Box` circular con fondo `surfaceVariant`, que actúa como placeholder y como estado de error si el asset no existe, por lo que la pantalla ya no rompe. El tamaño, el recorte circular y el `contentDescription` se mantienen.
- **Motivo:** Evitar trabajo de I/O y decodificación en cada recomposición y en el hilo principal, y tolerar la ausencia del asset (fuera de Git).
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/feed/presentation/ui/components/HeaderSection.kt`, `.opencode/CHANGELOG.md`.
- **Verificación:** Verificado por el usuario.

## 2026-12-11 — Informe de series por músculo y periodos móviles

- **Fecha:** 2026-12-11
- **Descripción:** Se rediseñó la feature `informe`. `InformeSummaryCard` y el selector de periodo dejaron de mostrar borde. `InformePeriodSelector` pasó a una sola fila con cuatro opciones: «7 Días», «30 Días», «3 meses» y «Este año». El filtrado de `InformeRepositoryImpl` cambió a rangos móviles: últimos 7 días, últimos 30 días, últimos 90 días y desde el 1 de enero del año actual. `InformeSummary` expone `weeksInPeriod`, calculado con las semanas transcurridas del periodo (mínimo 1). Se extrajo el item del bucle a `MuscleGroupSeriesItem`, que muestra el grupo muscular, el total como «N series», la media semanal frente a la meta (`minSets-maxSets`) y una barra de progreso: verde dentro de la meta, azul por debajo y rojo por encima. `MuscleGroupSeriesList` agrupa todos los items en una única card con el título «Series por músculo» y una leyenda de colores con puntos distribuidos a todo el ancho. Los colores compartidos viven en `MuscleGroupSeriesColors.kt`. Se añadieron el texto de ayuda del informe y los recursos de los nuevos textos.
- **Motivo:** Unificar el diseño de la pantalla de informe, mostrar la evolución semanal por grupo muscular y facilitar la comparación visual con la meta semanal.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/informe/domain/model/InformeModels.kt`, `app/src/main/java/com/piodev/habityfit/features/informe/data/repository/InformeRepositoryImpl.kt`, `app/src/main/java/com/piodev/habityfit/features/informe/presentation/ui/InformeScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/informe/presentation/ui/components/InformeSelectorSection.kt`, `app/src/main/java/com/piodev/habityfit/features/informe/presentation/ui/components/InformeSelectorOption.kt`, `app/src/main/java/com/piodev/habityfit/features/informe/presentation/ui/components/InformeSummarySection.kt`, `app/src/main/java/com/piodev/habityfit/features/informe/presentation/ui/components/InformeSummaryCard.kt`, `app/src/main/java/com/piodev/habityfit/features/informe/presentation/ui/components/MuscleGroupSection.kt`, `app/src/main/java/com/piodev/habityfit/features/informe/presentation/ui/components/MuscleGroupItem.kt`, `app/src/main/java/com/piodev/habityfit/features/informe/presentation/ui/components/MuscleGroupLegend.kt`, `app/src/main/java/com/piodev/habityfit/core/theme/Theme.kt`, `app/src/main/java/com/piodev/habityfit/core/theme/LegendItem.kt`, `app/src/main/java/com/piodev/habityfit/core/componets/TextSectionTitle.kt`, `app/src/main/res/values/strings.xml`, `.opencode/CHANGELOG.md`.
- **Verificación:** Verificado por el usuario. El usuario optó por cambios de diseño, nombres de clases y ajustes propios.

## 2026-12-11 — Rediseño de la calculadora de 1RM (RM)

- **Fecha:** 2026-12-11
- **Descripción:** Rediseño completo de la feature RM. `RMScreen` dejó de usar `LazyVerticalGrid` y pasó a ser un único `Column` con `verticalScroll`; muestra el 1RM destacado con `RMFirstResultItem`, el texto «Peso aproximado según las repeticiones» y el resto de resultados en filas manuales de tres mediante `chunked(3)`, con un `TextHelp` informativo arriba y otro de advertencia abajo. `RMResultItem` quedó como una card sencilla sin borde, con textos alineados a la izquierda y sombra de 6 dp. Se separó `RMFirstResultItem` como componente independiente (se eliminó la lógica `isPrimary` de `RMResultItem`), con «Tu 1RM estimado», el peso y el icono `FitnessCenter` dentro de `HfShapeCookie`, una nueva forma de galleta de 9 lóbulos creada en `core/theme`. En `RMInputSelector` los campos de peso y repeticiones se dividieron en dos cards independientes; los controles `-`/`+` pasaron a texto sin fondo y tamaño reducido, y el bloque `- número +` se envolvió en un `Surface` con fondo `surface` y sombra de 6 dp. Para estabilizar la edición, el número ocupa un slot de ancho flexible y alto fijo y la edición usa `BasicTextField`, evitando que el `OutlinedTextField` agrande el `Surface` y rompa las dimensiones. Se actualizaron los textos de ayuda para mencionar la fórmula de Brzycki y que la estimación es más fiable con 10 repeticiones o menos y cerca del fallo.
- **Motivo:** Mejorar la legibilidad y jerarquía visual de la calculadora, separar responsabilidades entre componentes, evitar desbordamientos al editar los valores y explicar al usuario el origen y las limitaciones de la estimación.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/rm/presentation/ui/RMScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/rm/presentation/ui/components/RMResultItem.kt`, `app/src/main/java/com/piodev/habityfit/features/rm/presentation/ui/components/RMFirstResultItem.kt` (nuevo), `app/src/main/java/com/piodev/habityfit/features/rm/presentation/ui/components/RMInputSelector.kt`, `app/src/main/java/com/piodev/habityfit/core/theme/HfShapeCookie.kt` (nuevo), `app/src/main/res/values/strings.xml`, `.opencode/CHANGELOG.md`.
- **Verificación:** Verificado por el usuario, que optó por cambios menores.

## 2026-12-10 — Limpieza del feed tras la sincronización de entrada

- **Fecha:** 2026-12-10
- **Descripción:** `FeedEventDao` incorpora `getVisibleFeedEvents(currentUserId)`, que filtra en SQL los eventos no borrados y de otros usuarios; el filtro admite `currentUserId = null`. `FeedRepositoryImpl` usa esa consulta en lugar de cargar todo el feed y filtrarlo en memoria. La retención de 10 días deja de aplicarse en la lectura y vive únicamente en `LimitsConfig.FEED_RETENTION_DAYS`. `MainViewModel.checkSession()` ejecuta `cleanOldFeedEvents()` una sola vez al entrar en la app, después del intento de sincronización. La limpieza borra todos los eventos antiguos, incluidos `PENDING` y los del usuario actual, porque ya no serían visibles para otros usuarios.
- **Motivo:** Evitar cargar y filtrar el feed completo en memoria y retirar de forma controlada los eventos fuera de retención.
- **Archivos afectados:** `core/database/src/main/java/com/piodev/database/dao/FeedEventDao.kt`, `app/src/main/java/com/piodev/habityfit/core/config/LimitsConfig.kt`, `app/src/main/java/com/piodev/habityfit/features/feed/data/repository/FeedRepositoryImpl.kt`, `app/src/main/java/com/piodev/habityfit/presentation/MainViewModel.kt`, `core/database/src/androidTest/java/com/piodev/database/FeedEventDaoTest.kt` (nuevo), `.opencode/TASK.md`.
- **Verificación:** Validado por el usuario, que optó por eliminar la lógica doble de retención y dejar el filtro de 10 días únicamente en la limpieza.

## 2026-12-10 — Tests de CI en cada push

- **Fecha:** 2026-12-10
- **Descripción:** El workflow `CI` deja de limitar `push` a `main`: los tests de unidad se ejecutan en cada push a cualquier rama. Los `pull_request` siguen ejecutándose solo contra `main`.
- **Motivo:** Detectar regresiones antes de fusionar, no solo después de llegar a `main`.
- **Archivos afectados:** `.github/workflows/ci.yml`.
- **Verificación:** Validado por el usuario.

## 2026-12-09 — Feedback visual al sincronizar la cuenta

- **Fecha:** 2026-12-09
- **Descripción:** `AccountMenuViewModel` captura el `Result<Unit>` de `SyncRepository.syncAll()` y expone `syncStatus` (`SyncStatus.IDLE`, `SUCCESS`, `ERROR`). Tras sincronizar, el estado queda en `SUCCESS` o `ERROR` durante 3 segundos y vuelve a `IDLE`; un nuevo `sync()` cancela el job anterior. En `AccountScreen` el icono `Refresh` de la barra superior se tiñe de verde (`#4CAF50`) al tener éxito y de `MaterialTheme.colorScheme.error` al fallar, usando `LocalContentColor` cuando está inactivo.
- **Motivo:** Dar feedback inmediato y no intrusivo del resultado de la sincronización sin añadir diálogos.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/account/viewmodel/AccountMenuViewModel.kt`, `app/src/main/java/com/piodev/habityfit/features/account/AccountScreen.kt`.
- **Verificación:** Validado por el usuario.

## 2026-12-09 — Logout seguro con confirmación al perder datos

- **Fecha:** 2026-12-09
- **Descripción:** `AuthRepository.logout()` pasa a devolver `Result<Unit>`: intenta `pushLocalChanges()` y, si falla o quedan pendientes (`SyncRepository.hasPendingChanges()`), no borra la BD ni la sesión. `MainViewModel` expone `isLoggingOut` y `showLogoutConfirm`; en fallo se queda en `Home` y `MainActivity` muestra un diálogo para confirmar la pérdida de datos. Confirmar ejecuta `forceLogout()` (borra BD y sesión) y cancelar anula el logout. No se usa `NetworkHelper`.
- **Motivo:** Evitar perder cambios locales sin sincronizar al cerrar sesión, pidiendo confirmación explícita en lugar de bloquear siempre el logout.
- **Archivos afectados:** `core/data/src/main/java/com/piodev/data/repository/SyncRepository.kt`, `core/data/src/main/java/com/piodev/data/repository/SyncRepositoryImpl.kt`, `core/data/src/test/java/com/piodev/data/repository/SyncRepositoryImplTest.kt`, `app/src/main/java/com/piodev/habityfit/features/auth/domain/repository/AuthRepository.kt`, `app/src/main/java/com/piodev/habityfit/features/auth/data/repository/AuthRepositoryImpl.kt`, `app/src/test/java/com/piodev/habityfit/features/auth/data/repository/AuthRepositoryImplTest.kt` (nuevo), `app/src/main/java/com/piodev/habityfit/presentation/MainViewModel.kt`, `app/src/main/java/com/piodev/habityfit/presentation/MainActivity.kt`, `app/src/main/res/values/strings.xml`.
- **Verificación:** Validado por el usuario.

## 2026-12-07 — `POSITION` en ejercicios y secciones de posición/movimiento

- **Fecha:** 2026-12-07
- **Descripción:** Se añadió `position` (`POSITION`) al DTO de red, entidad de Room, modelo de dominio y todos los mappers de ejercicio. Room sube a versión 8 con `MIGRATION_7_8` (`ALTER TABLE EXERCISE ADD COLUMN POSITION TEXT`) y test de migración `7→8`. En `ExerciseDetailOverlay` la descripción se sustituye por secciones ordenadas: «Posición inicial» y «Movimiento», cada una con círculo numerado de 40dp, ocultando las que estén vacías o nulas y numerando las visibles de forma consecutiva. El resto del detalle no cambia.
- **Motivo:** Alinear el cliente con el nuevo campo del backend y mostrar la posición inicial del ejercicio junto al movimiento.
- **Archivos afectados:** `core/network/src/main/java/com/piodev/network/dto/sync/ExerciseDto.kt`, `core/database/src/main/java/com/piodev/database/entities/ExerciseEntity.kt`, `core/database/src/main/java/com/piodev/database/AppDatabase.kt`, `core/database/src/main/java/com/piodev/database/migrations/DatabaseMigrations.kt`, `core/database/src/androidTest/java/com/piodev/database/MigrationTest.kt`, `core/data/src/main/java/com/piodev/data/model/Exercise.kt`, `core/data/src/main/java/com/piodev/data/mapper/ExerciseMappers.kt`, `core/data/src/test/java/com/piodev/data/mapper/ExerciseMappersTest.kt`, `core/data/src/test/java/com/piodev/data/mapper/WorkoutMappersTest.kt`, `core/data/src/test/java/com/piodev/data/mapper/RoutineMappersTest.kt`, `app/src/test/java/com/piodev/habityfit/features/routine/presentation/viewmodel/RoutineFormViewModelTest.kt`, `app/src/main/java/com/piodev/habityfit/features/exercises/presentation/ui/componets/ExerciseDetailOverlay.kt`, `app/src/main/res/values/strings.xml`, `.opencode/ARCHITECTURE.md`.
- **Verificación:** Validado por el usuario, el usuario optó por cambios menores.

## 2026-12-07 — Reloj de descanso dentro de la foto en edición de series

- **Fecha:** 2026-12-07
- **Descripción:** `RestTimerOverlay` deja de mostrarse a pantalla completa y pasa a ocupar el hueco de la foto/GIF de `SetEditScreen` mientras `timerValue > 0`. El reloj se muestra compacto (texto de 64sp, indicador de 44dp) dentro del mismo `aspectRatio(1.2f)` y con esquinas redondeadas. El icono de la barra superior se mantiene y reinicia el temporizador si se vuelve a pulsar. La cancelación pasa de un toque a doble toque. El texto de ayuda cambia a `workout_set_edit_timer_helper_text` («ⓘ Doble clic en el reloj para quitarlo») cuando el reloj está activo y vuelve al texto original al terminar o cancelarse. Sin animación de transición.
- **Motivo:** Mantener la foto visible el máximo tiempo posible y evitar tapar toda la pantalla durante el descanso, además de dejar clara la acción de doble toque para quitar el reloj.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/SetEditScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/componets/RestTimerOverlay.kt`, `app/src/main/res/values/strings.xml`.
- **Verificación:** Validado por el usuario, el usuario optó por cambios menores.

## 2026-12-07 — Tests de migraciones de Room

- **Fecha:** 2026-12-07
- **Descripción:** Se añadió `MigrationTest` en `core/database/src/androidTest` con cobertura de los saltos `1→2`, `2→3`, `3→4`, `4→5`, `5→6` y `6→7`. Cada test crea la base antigua con SQL crudo, aplica la migración real desde `DatabaseMigrations` y verifica tablas, columnas, índices y conservación de datos. Se eliminó el antiguo `DatabaseMigrationTest` al quedar cubierto por el nuevo test. Se activó `exportSchema = true`, KSP `room.schemaLocation` en `core/database/schemas`, `room-testing` en el catálogo y el directorio de esquemas como assets de `androidTest`.
- **Motivo:** Detectar pérdidas de datos o esquemas inconsistentes en futuras versiones de Room.
- **Decisión:** No se fabrican los JSON históricos `1..6` porque nunca se exportaron; solo se generará `7.json` al compilar. Los saltos intermedios se validan por SQL/datos y no con `MigrationTestHelper`.
- **Archivos afectados:** `core/database/src/androidTest/java/com/piodev/database/MigrationTest.kt` (nuevo), `core/database/src/androidTest/java/com/piodev/database/DatabaseMigrationTest.kt` (eliminado), `core/database/src/main/java/com/piodev/database/AppDatabase.kt`, `core/database/build.gradle.kts`, `gradle/libs.versions.toml`, `.opencode/ARCHITECTURE.md`.
- **Verificación:** Validados y ejecutados por el usuario.

## 2026-12-06 — Migraciones de Room en archivo dedicado

- **Fecha:** 2026-12-06
- **Descripción:** Se movieron `MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`, `MIGRATION_4_5`, `MIGRATION_5_6` y `MIGRATION_6_7` desde `di/DatabaseModule.kt` al nuevo `object DatabaseMigrations` en `com.piodev.database.migrations`, conservando el SQL sin cambios y exponiendo `ALL`. `DatabaseModule` pasa a registrar todas con un único `.addMigrations(*DatabaseMigrations.ALL)`. Se actualizó el import de `DatabaseMigrationTest`.
- **Motivo:** Centralizar el SQL de migraciones y dejar `DatabaseModule` solo con la provisión de dependencias.
- **Archivos afectados:** `core/database/src/main/java/com/piodev/database/migrations/DatabaseMigrations.kt` (nuevo), `core/database/src/main/java/com/piodev/database/di/DatabaseModule.kt`, `core/database/src/androidTest/java/com/piodev/database/DatabaseMigrationTest.kt`, `.opencode/ARCHITECTURE.md`.
- **Verificación:** Validado por el usuario.

## 2026-12-06 — Título en la sesión de entrenamiento

- **Fecha:** 2026-12-06
- **Descripción:** Se añadió `TITLE` nullable a `WORKOUT_SESSIONS` (Room versión 7 y `MIGRATION_6_7`), se propagó `title` por dominio, DTO y todos los mappers, y se guarda automáticamente el nombre de la rutina al crear la sesión. El título se puede editar en `WorkoutEditScreen` (máximo 25 caracteres) y se muestra en `WorkoutDetailCard` con `titleMedium`/`onSurface`, mientras las notas pasan a `bodySmall`/`onSurfaceVariant`. Si no hay título, no se pinta esa línea. Las sesiones antiguas quedan con `title = null`.
- **Motivo:** Que el cliente recuerde qué rutina consumió cada sesión sin introducir el título manualmente, manteniéndolo como snapshot aunque la rutina se renombre o borre.
- **Archivos afectados:** `core/database/src/main/java/com/piodev/database/AppDatabase.kt`, `core/database/src/main/java/com/piodev/database/di/DatabaseModule.kt`, `core/database/src/main/java/com/piodev/database/entities/WorkoutSessionEntity.kt`, `core/database/src/main/java/com/piodev/database/dao/WorkoutDao.kt`, `core/network/src/main/java/com/piodev/network/dto/sync/WorkoutSessionDto.kt`, `core/data/src/main/java/com/piodev/data/model/WorkoutSession.kt`, `core/data/src/main/java/com/piodev/data/mapper/WorkoutMappers.kt`, `core/data/src/test/java/com/piodev/data/mapper/WorkoutMappersTest.kt`, `app/src/main/java/com/piodev/habityfit/core/config/LimitsConfig.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/data/repository/WorkoutRepositoryImpl.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/domain/repository/WorkoutRepository.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/state/WorkoutFormState.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/viewmodel/WorkoutFormViewModel.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/WorkoutEditScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/componets/WorkoutDetailCard.kt`, `app/src/main/res/values/strings.xml`, `.opencode/ARCHITECTURE.md`.
- **Verificación:** Validado por el usuario, el usuario optó por cambios menores.

## 2026-12-05 — Textos de ayuda, chips reutilizables

- **Fecha:** 2026-12-05
- **Contexto previo:** Antes de arrancar el agente, el usuario completó los ajustes visuales iniciales: eliminó los bordes de `FeedEventCard`, `ExerciseDetailCard` y `RoutineDetailCard`, retiró el salto de línea del texto de cabecera del feed, añadió los hints informativos con `ⓘ` en rutinas, entrenamientos, detalle de ejercicio y edición de series, aplicó justificación con hyphenation y `LineBreak.Paragraph`, mostró el descanso configurado en `SetEditScreen` mediante `restSeconds` del ViewModel, bloqueó la orientación vertical de `MainActivity` y reorganizó el estado de `SetEditViewModel`.
- **Descripción:** Se centralizó el estilo de los textos de ayuda en el composable `TextHelp` y se sustituyeron las implementaciones duplicadas en las pantallas de rutinas, rutinas de entrenamiento, historial de entrenamientos, edición de series y detalle de ejercicio. También se extrajo el antiguo `DetailChip` a `BorderedText`, reutilizándolo en grupos musculares, equipo necesario y el indicador de segundos de descanso. Se conservaron paddings, colores, estilos y forma, y se limpiaron imports duplicados.
- **Motivo:** Evitar duplicación de estilos y contenedores, unificar la presentación de los textos de ayuda y mantener los ajustes visuales solicitados por el usuario.
- **Archivos afectados:** `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/piodev/habityfit/core/componets/TextHelp.kt` (nuevo), `app/src/main/java/com/piodev/habityfit/core/componets/BorderedText.kt` (nuevo), `app/src/main/java/com/piodev/habityfit/features/exercises/presentation/ui/componets/ExerciseDetailOverlay.kt`, `app/src/main/java/com/piodev/habityfit/features/feed/presentation/ui/components/FeedEventCard.kt`, `app/src/main/java/com/piodev/habityfit/features/feed/presentation/ui/components/HeaderSection.kt`, `app/src/main/java/com/piodev/habityfit/features/routine/presentation/ui/RoutineScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/routine/presentation/ui/RoutineListScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/routine/presentation/ui/components/ExerciseDetailCard.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/WorkoutScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/WorkoutListScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/SetEditScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/componets/RoutineDetailCard.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/viewmodel/SetEditViewModel.kt` y `app/src/main/res/values/strings.xml`.
- **Verificación:** Cambios validados por el usuario.

## 2026-12-04 — Detalle de ejercicio desde la foto y vista enriquecida

- **Fecha:** 2026-12-04
- **Descripción:** La foto/GIF de `SetEditScreen` ahora es pulsable y abre `ExerciseDetailOverlay` con el ejercicio correspondiente. El overlay se cierra con doble toque en cualquier punto o con el botón atrás, muestra el aviso «Doble click para ir atrás», aplica margen y proporción `1.2` a la imagen, y añade secciones de grupos musculares y equipo necesario como chips con borde redondeado. También carga y muestra el historial de progreso (1RM y peso máximo) igual que en `ExercisesScreen`. La descripción usa `onSurfaceVariant` para mantener la misma legibilidad que los chips en modo nocturno. `WorkoutRepository.getExerciseByWorkoutExerciseId` pasa a devolver `Exercise` con los grupos musculares cargados.
- **Motivo:** Acceder al detalle del ejercicio desde la edición de series y ofrecer una vista completa con contexto, material necesario e historial de progreso.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/exercises/presentation/ui/componets/ExercisePatternViewer.kt`, `app/src/main/java/com/piodev/habityfit/features/exercises/presentation/ui/componets/ExerciseDetailOverlay.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/SetEditScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/viewmodel/SetEditViewModel.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/domain/repository/WorkoutRepository.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/data/repository/WorkoutRepositoryImpl.kt`, `app/src/main/res/values/strings.xml`, `app/src/test/java/com/piodev/habityfit/features/workout/presentation/viewmodel/SetEditViewModelTest.kt`.
- **Verificación:** Cambios validados progresivamente por el usuario; este optó por realizarlos de forma manual.

## 2026-12-04 — Marcar serie completada con botón check

- **Fecha:** 2026-12-04
- **Descripción:** Se añadió `COMPLETED` a `EXERCISE_SETS` (Room versión 6 y `MIGRATION_5_6`), se propagó `completed` por dominio, DTO y mappers, y se creó `SetEvent.OnCompletedChanged` para alternar el estado con autosave mediante `updateSet`. En `SetEditorRow` se añadió un `IconButton` con icono de check cuadrado (`CheckBox`/`CheckBoxOutlineBlank`) y se adaptó el círculo del número de serie (`primary`/`onPrimary` cuando está completada).
- **Motivo:** Permitir marcar y desmarcar series completadas de forma persistente y sincronizada.
- **Archivos afectados:** `core/database/src/main/java/com/piodev/database/entities/ExerciseSetEntity.kt`, `core/database/src/main/java/com/piodev/database/AppDatabase.kt`, `core/database/src/main/java/com/piodev/database/di/DatabaseModule.kt`, `core/data/src/main/java/com/piodev/data/model/ExerciseSet.kt`, `core/data/src/main/java/com/piodev/data/mapper/WorkoutMappers.kt`, `core/network/src/main/java/com/piodev/network/dto/sync/ExerciseSetDto.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/data/repository/WorkoutRepositoryImpl.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/state/SetEvent.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/viewmodel/SetEditViewModel.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/componets/SetEditorRow.kt`, `app/src/main/res/values/strings.xml`, tests de mappers y ViewModel, `.opencode/ARCHITECTURE.md`.
- **Verificación:** Validado por el usuario, el usuario optó por cambios menores.

## 2026-12-03 — Rediseño de la edición de series

- **Fecha:** 2026-12-03
- **Descripción:** `SetEditScreen` muestra el nombre del ejercicio en el título (con fallback a `Editar Series`), la foto/GIF del ejercicio a ancho completo con proporción `1.2` y una sección `Series` antes de la cabecera de columnas. Se eliminó el contenedor `Row`/`Box` que limitaba la imagen a la mitad del ancho. `SetEditorRow` incorpora una cabecera única `# KG Reps/Seg RPE` alineada con los campos, elimina labels y placeholder de los `OutlinedTextField`, reduce la separación entre filas y muestra el número de serie centrado en un círculo de 32.dp. Se añadió el rol `surfaceContainer` a `Theme.kt` (`#1E211B` oscuro / `#EEEFE3` claro).
- **Motivo:** Simplificar la edición de series y mejorar la legibilidad y el aprovechamiento del espacio de la pantalla.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/SetEditScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/componets/SetEditorRow.kt`, `app/src/main/java/com/piodev/habityfit/core/theme/Theme.kt` y `app/src/main/res/values/strings.xml`.
- **Verificación:** Validado y confirmado por el usuario.

## 2026-12-03 — Agrupación mensual de sesiones de entrenamiento

- **Fecha:** 2026-12-03
- **Descripción:** Se reutilizó `groupByMonth` para agrupar las sesiones de workout por su `date` de más reciente a más antiguo. Se creó `WorkoutMonthGroupCard`, que pinta la cabecera `Mes Año` y una carta unificada con las sesiones separadas por divisores. `WorkoutDetailCard` pasó de ser una carta propia a una fila reutilizable dentro de la carta mensual, conservando click, finalización de duración y swipe individuales. `WorkoutScreen` consume los grupos con confirmación de borrado independiente mediante `pendingDeleteWorkoutId`.
- **Motivo:** Mejorar la organización visual de las sesiones de entrenamiento agrupándolas por mes sin perder las acciones individuales existentes.
- **Archivos afectados:** `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/componets/WorkoutMonthGroupCard.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/componets/WorkoutDetailCard.kt`, `app/src/main/java/com/piodev/habityfit/features/workout/presentation/ui/WorkoutScreen.kt`.
- **Verificación:** Validado por el usuario, el usuario optó por cambios menores en la estructura de la carta.

## 2026-12-03 — Agrupación mensual de rutinas

- **Fecha:** 2026-12-03
- **Descripción:** Se añadió `createdAt` al modelo de dominio `Routine` y se propagó desde los mappers de Room y DTO. Se creó la utilidad compartida `groupByMonth`, que agrupa por mes con clave `yyyy-MM` y etiqueta tipo `Noviembre 2026`, ordenando grupos y elementos de más reciente a más antiguo. Se creó `RoutineMonthGroupCard` para renderizar una cabecera de mes y una carta unificada con las rutinas separadas, manteniendo click, envío y swipe individuales. `RoutineSelectionItem` pasó de ser una carta propia a una fila reutilizable dentro de la carta mensual, y `RoutineScreen` consume los grupos con confirmación de borrado independiente.
- **Motivo:** Mejorar la organización visual de las rutinas agrupándolas por mes sin perder las acciones individuales existentes.
- **Archivos afectados:** `core/data/src/main/java/com/piodev/data/model/Routine.kt`, `core/data/src/main/java/com/piodev/data/mapper/RoutineMappers.kt`, `app/src/main/java/com/piodev/habityfit/core/util/MonthGrouping.kt`, `app/src/main/java/com/piodev/habityfit/features/routine/presentation/ui/components/RoutineMonthGroupCard.kt`, `app/src/main/java/com/piodev/habityfit/features/routine/presentation/ui/components/RoutineSelectionItem.kt`, `app/src/main/java/com/piodev/habityfit/features/routine/presentation/ui/RoutineScreen.kt`, `app/src/main/java/com/piodev/habityfit/features/routine/presentation/viewmodel/RoutineFormViewModel.kt`, `core/data/src/test/java/com/piodev/data/mapper/RoutineMappersTest.kt`.
- **Verificación:** Validado por el usuario, que aplicó un ajuste menor posterior.

## 2026-12-02 — Tests unitarios en los módulos principales

- **Fecha:** 2026-12-02
- **Descripción:** Se añadió una base de tests unitarios JVM con JUnit 4 y MockK en `:app`, `:core:data`, `:core:database` y `:core:network`. Se cubrieron validadores (`Validator`, `LimitsConfig` y `RMCalculateUseCase`), los cinco grupos de mappers de `:core:data`, los ViewModels de autenticación, medidas, rutinas y entrenos, la lógica de push/pull de `SyncRepositoryImpl`, los `TypeConverter` de Room y los adaptadores y DTOs de Moshi. Se añadieron `kotlinx-coroutines-test` y `MainDispatcherRule` para controlar `viewModelScope`. En `:core:database` se optó por tests JVM puros de convertidores y modelos, sin Room real, Robolectric ni emulador.
- **Motivo:** Proteger mappers, validadores, ViewModels y sincronización frente a regresiones sin depender de dispositivos ni de la base de datos real.
- **Archivos afectados:** `app/build.gradle.kts`, `core/data/build.gradle.kts`, `app/src/test/...`, `core/data/src/test/...`, `core/database/src/test/...` y `core/network/src/test/...`.
- **Verificación:** Validado por el usuario; tests unitarios ejecutados con `./gradlew testDebugUnitTest` en su entorno.

## 2026-12-02 — Integración continua para tests unitarios

- **Fecha:** 2026-12-02
- **Descripción:** Se añadió `.github/workflows/ci.yml` para ejecutar `./gradlew testDebugUnitTest --no-daemon` en `ubuntu-latest` con JDK 17 Temurin y caché de Gradle. El workflow se activa en pushes y pull requests dirigidos a `main`, y da permisos de ejecución a `gradlew` antes de lanzar los tests.
- **Motivo:** Verificar automáticamente que los tests unitarios pasan en cada cambio dirigido a la rama principal, sin compilar la app ni ejecutar tests instrumentados.
- **Archivos afectados:** `.github/workflows/ci.yml`.
- **Verificación:** Configuración revisada y validada por el usuario; pendiente de ejecución en el primer push o pull request a `main`.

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
