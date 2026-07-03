package com.intellibed.entity;

import com.intellibed.enums.Gender;
import com.intellibed.enums.PatientPriority;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String mrn;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    private String phone;
    private String email;
    private String address;

    @Column(nullable = false)
    private String disease;

    @Column(nullable = false)
    @Builder.Default
    private Boolean emergency = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean icuRequired = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isolationRequired = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PatientPriority priority = PatientPriority.NORMAL;

    private String doctorSpecialty;
    private String requiredEquipment;

    @Column(nullable = false)
    @Builder.Default
    private Boolean inWaitingQueue = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public int getAge() {
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
