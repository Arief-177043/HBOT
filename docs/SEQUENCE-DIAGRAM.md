# Sequence Diagram — Smart Patient Admission

```mermaid
sequenceDiagram
    actor Receptionist
    participant API as PatientController
    participant AS as AdmissionService
    participant BS as BedService
    participant Strategy as IntelligentBedAllocationStrategy
    participant Cmd as AdmitPatientCommand
    participant State as BedStateContext
    participant WS as BedEventPublisher
    participant DB as PostgreSQL

    Receptionist->>API: POST /patients/{id}/admit
    API->>AS: smartAdmit(patientId)
    AS->>BS: recommendBed(patient)
    BS->>Strategy: allocate(patient)
    Strategy->>DB: findAvailableBeds(FREE)
    DB-->>Strategy: List<Bed>
    Strategy-->>BS: AllocationResultDto
    BS-->>AS: best bed + confidence

    alt Bed Available
        AS->>Cmd: execute()
        Cmd->>State: occupy(bed)
        Cmd->>DB: save admission
        Cmd->>WS: publishBedUpdate()
        Cmd->>WS: publishDashboardUpdate()
        WS-->>Receptionist: WebSocket notification
        AS-->>API: AdmissionDto
        API-->>Receptionist: 200 OK
    else No Bed Available
        AS->>AS: addToQueue(patient)
        AS-->>Receptionist: 409 Conflict (waiting queue)
    end
```

## Discharge & Auto-Allocation Sequence

```mermaid
sequenceDiagram
    participant AS as AdmissionService
    participant Cmd as DischargePatientCommand
    participant State as BedStateContext
    participant WQ as WaitingQueueService
    participant Strategy as IntelligentBedAllocationStrategy

    AS->>Cmd: execute()
    Cmd->>State: discharge(bed) → CLEANING
    Note over Cmd: Bed enters cleaning workflow
    Cmd->>WQ: processQueueOnBedAvailable()
    WQ->>Strategy: allocate(nextPatient)
    alt Bed becomes FREE after cleaning
        WQ->>AS: smartAdmit(waitingPatient)
    end
```
