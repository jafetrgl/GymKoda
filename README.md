# GymKoda 💪

App Android para el seguimiento de entrenamientos de gimnasio.

## Características

- **Planificador semanal** — Define ejercicios por día de la semana con series, reps y tiempo de descanso objetivo
- **Sesión de entrenamiento activa** — Registra cada serie con reps y peso reales; arranca automáticamente el temporizador de descanso tras cada serie
- **Referencia de semana anterior** — Al entrenar, verás los pesos y reps que usaste la última vez que entrenaste ese día
- **Temporizador de descanso** — Visual con barra de progreso y colores (verde → amarillo → rojo)
- **Récords personales** — Se calculan automáticamente; consulta tu peso máximo y reps máximas por ejercicio

## Stack técnico

| Componente | Tecnología |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Navegación | Navigation Compose |
| Base de datos | Room (SQLite) |
| Arquitectura | MVVM + StateFlow |
| Lenguaje | Kotlin |

## Estructura del proyecto

```
app/src/main/java/com/gymkoda/
├── data/
│   ├── database/
│   │   ├── entities/          # PlannedExercise, WorkoutSession, ExerciseSet, PersonalRecord
│   │   ├── dao/               # DAOs para cada entidad
│   │   └── AppDatabase.kt
│   └── repository/
│       └── GymRepository.kt
├── viewmodel/
│   ├── PlannerViewModel.kt    # Gestión de la rutina planificada
│   ├── WorkoutViewModel.kt    # Sesión activa + temporizador
│   └── RecordsViewModel.kt    # Récords personales
├── ui/
│   ├── screens/
│   │   ├── WeeklyPlannerScreen.kt   # Vista de 7 días
│   │   ├── DayPlanScreen.kt         # Editar ejercicios de un día
│   │   ├── WorkoutScreen.kt         # Entrenar (registrar series)
│   │   └── RecordsScreen.kt         # Ver récords
│   ├── components/
│   │   └── RestTimer.kt
│   └── theme/
│       └── Theme.kt
└── MainActivity.kt
```

## Cómo compilar

Requisitos: Android Studio Ladybug+ o JDK 17 + Android SDK 34.

```bash
./gradlew assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/`.

## Flujo de uso

1. Abre la app → pantalla de **planificación semanal**
2. Toca **Planificar** en un día → añade ejercicios con nombre, series, reps y descanso
3. Toca **Entrenar** → aparecen tus ejercicios con los datos de la semana anterior como referencia
4. Por cada ejercicio toca **Registrar serie** → introduce reps y peso → el temporizador arranca automáticamente
5. Consulta tus récords en el icono 🏆 de la pantalla principal
