package com.intellibed.config;

import com.intellibed.entity.*;
import com.intellibed.enums.*;
import com.intellibed.pattern.factory.BedFactory;
import com.intellibed.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final HospitalRepository hospitalRepository;
    private final FloorRepository floorRepository;
    private final WardRepository wardRepository;
    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final EquipmentRepository equipmentRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final BedFactory bedFactory;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already initialized, skipping seed data");
            return;
        }

        log.info("Initializing IntelliBed AI sample data...");

        createUsers();
        Hospital hospital = createHospital();
        createEquipment();
        createSamplePatients();

        log.info("Sample data initialization complete. Hospital: {} with {} beds",
                hospital.getName(), bedRepository.count());
    }

    private void createUsers() {
        List<User> users = List.of(
                User.builder().username("admin").password(passwordEncoder.encode("admin123"))
                        .firstName("System").lastName("Administrator").email("admin@intellibed.ai")
                        .role(Role.ADMIN).department("IT").active(true).build(),
                User.builder().username("doctor").password(passwordEncoder.encode("doctor123"))
                        .firstName("Sarah").lastName("Mitchell").email("sarah.mitchell@intellibed.ai")
                        .role(Role.DOCTOR).department("Internal Medicine").specialty("Cardiology").active(true).build(),
                User.builder().username("reception").password(passwordEncoder.encode("reception123"))
                        .firstName("Emily").lastName("Johnson").email("emily.j@intellibed.ai")
                        .role(Role.RECEPTIONIST).department("Admissions").active(true).build(),
                User.builder().username("cleaner").password(passwordEncoder.encode("cleaner123"))
                        .firstName("Michael").lastName("Brown").email("michael.b@intellibed.ai")
                        .role(Role.CLEANER).department("Housekeeping").active(true).build(),
                User.builder().username("maintenance").password(passwordEncoder.encode("maintenance123"))
                        .firstName("David").lastName("Wilson").email("david.w@intellibed.ai")
                        .role(Role.MAINTENANCE_STAFF).department("Facilities").active(true).build()
        );
        userRepository.saveAll(users);
    }

    private Hospital createHospital() {
        Hospital hospital = Hospital.builder()
                .name("IntelliBed General Hospital")
                .address("100 Healthcare Boulevard")
                .city("Metro City")
                .state("MC")
                .zipCode("10001")
                .phone("+1-555-0100")
                .email("info@intellibed.ai")
                .totalBeds(48)
                .build();
        hospital = hospitalRepository.save(hospital);

        Floor floor1 = createFloor(hospital, 1, "Ground Floor");
        Floor floor2 = createFloor(hospital, 2, "Second Floor");
        Floor floor3 = createFloor(hospital, 3, "Third Floor - ICU");

        createWardWithBeds(floor1, "Emergency Ward", WardType.EMERGENCY, 8, 5, BedType.EMERGENCY, 4);
        createWardWithBeds(floor1, "General Ward A", WardType.GENERAL, 12, 15, BedType.GENERAL, 6);
        createWardWithBeds(floor2, "Pediatric Ward", WardType.PEDIATRIC, 8, 10, BedType.PEDIATRIC, 4);
        createWardWithBeds(floor2, "Maternity Ward", WardType.MATERNITY, 6, 12, BedType.MATERNITY, 3);
        createWardWithBeds(floor3, "ICU", WardType.ICU, 8, 3, BedType.ICU, 4);
        createWardWithBeds(floor3, "Isolation Ward", WardType.ISOLATION, 4, 8, BedType.ISOLATION, 2);

        hospital.setTotalBeds((int) bedRepository.count());
        return hospitalRepository.save(hospital);
    }

    private Floor createFloor(Hospital hospital, int number, String name) {
        Floor floor = Floor.builder()
                .hospital(hospital)
                .floorNumber(number)
                .name(name)
                .build();
        return floorRepository.save(floor);
    }

    private void createWardWithBeds(Floor floor, String name, WardType type, int capacity,
                                    int nurseDistance, BedType bedType, int bedCount) {
        Ward ward = Ward.builder()
                .floor(floor)
                .name(name)
                .wardType(type)
                .capacity(capacity)
                .nurseStationDistance(nurseDistance)
                .build();
        ward = wardRepository.save(ward);

        int roomsNeeded = (bedCount + 1) / 2;
        for (int r = 1; r <= roomsNeeded; r++) {
            Room room = Room.builder()
                    .ward(ward)
                    .roomNumber(name.substring(0, 1) + floor.getFloorNumber() + "-" + String.format("%02d", r))
                    .capacity(2)
                    .build();
            room = roomRepository.save(room);

            int bedsInRoom = (r == roomsNeeded && bedCount % 2 == 1) ? 1 : 2;
            for (int b = 1; b <= bedsInRoom && (r - 1) * 2 + b <= bedCount; b++) {
                String bedNumber = room.getRoomNumber() + "-B" + b;
                Bed bed = bedFactory.createBed(room, bedNumber, bedType);
                bedRepository.save(bed);
            }
        }
    }

    private void createEquipment() {
        List<Equipment> equipment = new ArrayList<>();
        String[][] items = {
                {"VENT-001", "VENTILATOR", "Hamilton C6 Ventilator"},
                {"VENT-002", "VENTILATOR", "Drager Evita V800"},
                {"OXY-001", "OXYGEN", "Oxygen Concentrator Pro"},
                {"OXY-002", "OXYGEN", "Portable Oxygen Unit"},
                {"ECG-001", "ECG", "Philips ECG Monitor"},
                {"ECG-002", "ECG", "GE MAC 5500"},
                {"HM-001", "HEART_MONITOR", "Mindray Patient Monitor"},
                {"HM-002", "HEART_MONITOR", "Philips IntelliVue"},
                {"IP-001", "INFUSION_PUMP", "B Braun Infusomat"},
                {"IP-002", "INFUSION_PUMP", "Alaris Pump Module"},
                {"WC-001", "WHEELCHAIR", "Standard Wheelchair"},
                {"WC-002", "WHEELCHAIR", "Bariatric Wheelchair"},
                {"DEF-001", "DEFIBRILLATOR", "Zoll AED Pro"},
                {"SUC-001", "SUCTION_UNIT", "Portable Suction Unit"}
        };

        for (String[] item : items) {
            equipment.add(Equipment.builder()
                    .serialNumber(item[0])
                    .equipmentType(EquipmentType.valueOf(item[1]))
                    .name(item[2])
                    .available(true)
                    .inUse(false)
                    .location("Equipment Storage")
                    .build());
        }
        equipmentRepository.saveAll(equipment);

        List<Bed> icuBeds = bedRepository.findByBedType(BedType.ICU);
        List<Equipment> ventilators = equipmentRepository.findByEquipmentType(EquipmentType.VENTILATOR);
        List<Equipment> monitors = equipmentRepository.findByEquipmentType(EquipmentType.HEART_MONITOR);

        for (int i = 0; i < Math.min(icuBeds.size(), ventilators.size()); i++) {
            Bed bed = icuBeds.get(i);
            bed.getEquipment().add(ventilators.get(i));
            bed.getEquipment().add(monitors.get(i % monitors.size()));
            bedRepository.save(bed);
        }
    }

    private void createSamplePatients() {
        List<Patient> patients = List.of(
                Patient.builder().firstName("John").lastName("Smith").mrn("MRN-10001")
                        .dateOfBirth(LocalDate.of(1985, 3, 15)).gender(Gender.MALE)
                        .disease("Pneumonia").emergency(false).icuRequired(false).isolationRequired(false)
                        .priority(PatientPriority.NORMAL).phone("555-1001").build(),
                Patient.builder().firstName("Maria").lastName("Garcia").mrn("MRN-10002")
                        .dateOfBirth(LocalDate.of(1972, 8, 22)).gender(Gender.FEMALE)
                        .disease("Cardiac Arrhythmia").emergency(true).icuRequired(true).isolationRequired(false)
                        .priority(PatientPriority.EMERGENCY).requiredEquipment("VENTILATOR,HEART_MONITOR")
                        .doctorSpecialty("Cardiology").phone("555-1002").build(),
                Patient.builder().firstName("Ethan").lastName("Taylor").mrn("MRN-10003")
                        .dateOfBirth(LocalDate.of(2018, 11, 5)).gender(Gender.MALE)
                        .disease("Asthma Exacerbation").emergency(false).icuRequired(false).isolationRequired(false)
                        .priority(PatientPriority.CHILD).phone("555-1003").build(),
                Patient.builder().firstName("Margaret").lastName("Davis").mrn("MRN-10004")
                        .dateOfBirth(LocalDate.of(1945, 1, 30)).gender(Gender.FEMALE)
                        .disease("Hip Fracture").emergency(false).icuRequired(false).isolationRequired(false)
                        .priority(PatientPriority.SENIOR_CITIZEN).phone("555-1004").build(),
                Patient.builder().firstName("Robert").lastName("Chen").mrn("MRN-10005")
                        .dateOfBirth(LocalDate.of(1990, 6, 18)).gender(Gender.MALE)
                        .disease("COVID-19").emergency(false).icuRequired(false).isolationRequired(true)
                        .priority(PatientPriority.CRITICAL).phone("555-1005").build()
        );
        patientRepository.saveAll(patients);
    }
}
