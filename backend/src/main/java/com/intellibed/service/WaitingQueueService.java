package com.intellibed.service;

import com.intellibed.dto.AdmissionDto;
import com.intellibed.entity.Patient;
import com.intellibed.enums.AuditAction;
import com.intellibed.enums.PatientPriority;
import com.intellibed.exception.IntelliBedException;
import com.intellibed.pattern.observer.BedEventPublisher;
import com.intellibed.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * PriorityQueue-based smart waiting queue for patients without available beds.
 */
@Service
@RequiredArgsConstructor
public class WaitingQueueService {

    private final PatientRepository patientRepository;
    private final @Lazy AdmissionService admissionService;
    private final AuditService auditService;
    private final BedEventPublisher eventPublisher;

    private final PriorityQueue<Patient> waitingQueue = new PriorityQueue<>(
            Comparator.comparingInt(p -> p.getPriority().getRank()));

    @Transactional
    public void addToQueue(Patient patient) {
        if (patient.getInWaitingQueue()) {
            return;
        }
        patient.setInWaitingQueue(true);
        if (patient.getPriority() == null) {
            patient.setPriority(determinePriority(patient));
        }
        patientRepository.save(patient);
        synchronized (waitingQueue) {
            waitingQueue.offer(patient);
        }
        auditService.log(AuditAction.WAITING_QUEUE, "Patient", patient.getId(), "system",
                "Patient " + patient.getFullName() + " added to waiting queue",
                null, patient.getPriority().name());
        eventPublisher.publishActivity("Patient " + patient.getFullName() + " entered waiting queue");
    }

    @Transactional
    public void processQueueOnBedAvailable() {
        synchronized (waitingQueue) {
            reloadQueue();
            while (!waitingQueue.isEmpty()) {
                Patient next = waitingQueue.peek();
                try {
                    AdmissionDto admission = admissionService.smartAdmit(
                            next.getId(), null, "system");
                    waitingQueue.poll();
                    eventPublisher.publishNotification("Patient Allocated",
                            "Waiting patient " + next.getFullName() + " allocated to bed " + admission.getBedNumber());
                    break;
                } catch (IntelliBedException e) {
                    break;
                }
            }
        }
    }

    private void reloadQueue() {
        waitingQueue.clear();
        List<Patient> waiting = patientRepository.findByInWaitingQueueTrue();
        waiting.forEach(waitingQueue::offer);
    }

    public PatientPriority determinePriority(Patient patient) {
        if (Boolean.TRUE.equals(patient.getEmergency())) {
            return PatientPriority.EMERGENCY;
        }
        if (Boolean.TRUE.equals(patient.getIcuRequired())) {
            return PatientPriority.ICU;
        }
        int age = patient.getAge();
        if (age < 18) {
            return PatientPriority.CHILD;
        }
        if (age >= 65) {
            return PatientPriority.SENIOR_CITIZEN;
        }
        return PatientPriority.NORMAL;
    }

    @Transactional(readOnly = true)
    public List<Patient> getWaitingPatients() {
        synchronized (waitingQueue) {
            reloadQueue();
            return waitingQueue.stream().collect(Collectors.toList());
        }
    }

    public int getQueueSize() {
        return (int) patientRepository.findByInWaitingQueueTrue().size();
    }
}
