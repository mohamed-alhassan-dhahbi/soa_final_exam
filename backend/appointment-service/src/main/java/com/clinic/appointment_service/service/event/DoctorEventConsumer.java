package com.clinic.appointment_service.service.event;

import com.clinic.appointment_service.service.availability.SlotGenerationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorEventConsumer {

    private final SlotGenerationService slotGenerationService;

    /**
     * Consomme l evenement doctor.validated emis par admin-audit-service (M6).
     * Permet d initialiser un emploi du temps par defaut pour le medecin valide.
     */
    @KafkaListener(topics = "${app.kafka.topics.doctor-validated}")
    public void onDoctorValidated(Map<String, Object> event) {
        log.info("Received doctor.validated event: {}", event);
        UUID doctorId = UUID.fromString(event.get("doctorId").toString());
        // TODO: initialize a default schedule for the newly validated doctor
        log.info("Doctor {} validated - schedule initialization pending", doctorId);
    }
}