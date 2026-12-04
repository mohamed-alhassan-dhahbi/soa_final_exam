package com.clinic.appointment_service.service.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.appointments}")
    private String topic;

    public void publishBooked(Long appointmentId, UUID patientId, UUID doctorId, String startTime) {
        publish("appointment.booked", appointmentId, patientId, doctorId,
                Map.of("startTime", startTime));
    }

    public void publishCancelled(Long appointmentId, UUID patientId, UUID doctorId, String reason) {
        publish("appointment.cancelled", appointmentId, patientId, doctorId,
                Map.of("reason", reason));
    }

    public void publishRescheduled(Long appointmentId, UUID patientId, UUID doctorId,
                                   String oldStart, String newStart) {
        publish("appointment.rescheduled", appointmentId, patientId, doctorId,
                Map.of("oldStart", oldStart, "startTime", newStart));
    }

    public void publishCompleted(Long appointmentId, UUID patientId, UUID doctorId) {
        publish("appointment.completed", appointmentId, patientId, doctorId, Map.of());
    }

    // La clé = id du rendez-vous : les événements d'un même rendez-vous restent ordonnés.
    private void publish(String type, Long appointmentId, UUID patientId, UUID doctorId,
                         Map<String, Object> details) {
        Map<String, Object> payload = new HashMap<>(details);
        payload.put("type", type);
        payload.put("appointmentId", appointmentId);
        payload.put("patientId", patientId);
        payload.put("doctorId", doctorId);

        log.info("Publishing event {} for appointment {}", type, appointmentId);
        kafkaTemplate.send(topic, String.valueOf(appointmentId), payload)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Could not publish {} for appointment {}", type, appointmentId, error);
                    }
                });
    }
}
