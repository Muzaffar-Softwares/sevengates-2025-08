```mermaid
erDiagram
    SESSION ||--o{ STRENGTH_SET : has
    SESSION ||--o{ SET_LOG_WAL_ENTRY : applied_to

    DAY_LOG {
      long dateEpochDay PK
      double workload
      boolean proteinMet
      boolean creatineTaken
      float sleepHours
    }

    SESSION {
      long id PK
      date date
      string type
      int durationMinutes
      int perceivedExertion
    }

    STRENGTH_SET {
      long id PK
      long sessionId FK
      string exercise
      int reps
      float weightKg
      int rir
      string unilateralSide
      int seconds
      string advice
      long updatedAtEpochMillis
      string historyJson
    }

    SET_LOG_WAL_ENTRY {
      long id PK
      string draftId
      string setId
      string field
      string value
      long updatedAtEpochMillis
      long appliedSessionId FK
    }

    MOVEMENT_SNACK {
      long id PK
      long scheduledAtEpochMillis
      long doneAtEpochMillis
      long missedAtEpochMillis
    }

    SHARPNESS_ENTRY {
      long id PK
      long dateEpochDay
      int balanceSeconds
      int reactionMs
    }

    EQUIPMENT_PROFILE {
      long id PK
      string name
      string location
      string[] items
      float dumbbellMaxKg
      float[] platesKg
      long createdAtEpochMillis
      long updatedAtEpochMillis
    }

    LESSON_PROGRESS {
      string lessonId PK
      boolean completed
      long completedAtEpochMillis
    }

    HEALTH_SNAPSHOT {
      long dateEpochDay PK
      int steps
      int sleepMinutes
      int restingHeartRateBpm
      long syncedAtEpochMillis
    }

    ANALYTICS_EVENT {
      long id PK
      long timestamp
      string type
      string propertiesJson
    }
```
