erDiagram
    HOSPITAL ||--o{ FLOOR : has
    FLOOR ||--o{ WARD : contains
    WARD ||--o{ ROOM : contains
    ROOM ||--o{ BED : contains
    BED }o--o{ EQUIPMENT : equipped_with
    BED ||--o| PATIENT : assigned
    PATIENT ||--o{ ADMISSION : has
    BED ||--o{ ADMISSION : receives
    BED ||--o{ RESERVATION : reserved
    PATIENT ||--o{ RESERVATION : makes
    BED ||--o{ CLEANING_LOG : cleaned
    BED ||--o{ MAINTENANCE_LOG : maintained
    USER ||--o{ ADMISSION : admits
    USER ||--o{ AUDIT_LOG : performs

    HOSPITAL {
        uuid id PK
        string name
        int total_beds
    }
    FLOOR {
        uuid id PK
        int floor_number
        uuid hospital_id FK
    }
    WARD {
        uuid id PK
        string name
        string ward_type
        int capacity
        uuid floor_id FK
    }
    ROOM {
        uuid id PK
        string room_number
        uuid ward_id FK
    }
    BED {
        uuid id PK
        string bed_number
        string status
        string bed_type
        uuid room_id FK
        uuid patient_id FK
    }
    PATIENT {
        uuid id PK
        string mrn UK
        string disease
        boolean emergency
    }
    ADMISSION {
        uuid id PK
        uuid patient_id FK
        uuid bed_id FK
        timestamp admission_date
    }
    RESERVATION {
        uuid id PK
        uuid bed_id FK
        uuid patient_id FK
        timestamp expires_at
    }
