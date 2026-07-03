# Class Diagram

```mermaid
classDiagram
    class BedAllocationStrategy {
        <<interface>>
        +allocate(Patient) AllocationResultDto
    }
    class IntelligentBedAllocationStrategy {
        -BedRepository bedRepository
        +allocate(Patient) AllocationResultDto
        -scoreBed(Bed, Patient) BedScoreDto
    }
    class BedState {
        <<interface>>
        +occupy(Bed)
        +discharge(Bed)
        +startCleaning(Bed)
    }
    class BedStateContext {
        -Map~BedStatus,BedState~ states
        +occupy(Bed)
        +discharge(Bed)
    }
    class FreeBedState
    class OccupiedBedState
    class CleaningBedState
    class BedCommand {
        <<interface>>
        +execute() Admission
        +undo()
    }
    class AdmitPatientCommand
    class DischargePatientCommand
    class BedFactory {
        +createBed(Room, String, BedType) Bed
    }
    class AdmissionBuilder {
        +withPatient(Patient) AdmissionBuilder
        +withBed(Bed) AdmissionBuilder
        +build() Admission
    }
    class BedEventPublisher {
        +publishBedUpdate(Bed)
        +publishDashboardUpdate()
    }
    class WaitingQueueService {
        -PriorityQueue~Patient~ waitingQueue
        +addToQueue(Patient)
        +processQueueOnBedAvailable()
    }

    BedAllocationStrategy <|.. IntelligentBedAllocationStrategy
    BedState <|.. FreeBedState
    BedState <|.. OccupiedBedState
    BedState <|.. CleaningBedState
    BedStateContext --> BedState
    BedCommand <|.. AdmitPatientCommand
    BedCommand <|.. DischargePatientCommand
    AdmitPatientCommand --> AdmissionBuilder
    AdmitPatientCommand --> BedStateContext
    AdmitPatientCommand --> BedEventPublisher
```
