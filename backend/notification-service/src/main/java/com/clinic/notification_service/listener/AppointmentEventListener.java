package com.clinic.notification_service.listener;

import com.clinic.notification_service.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

@Component
public class AppointmentEventListener {

    private static final Logger log = LoggerFactory.getLogger(AppointmentEventListener.class);

    private final NotificationService notifications;

    public AppointmentEventListener(NotificationService notifications) {
        this.notifications = notifications;
    }

    @KafkaListener(topics = "${app.kafka.topics.appointments}")
    public void onEvent(Map<String, Object> event) {
        String type = text(event, "type", "eventType", "status");
        String kind = detectKind(type);
        if (kind == null) {
            log.info("Événement ignoré (type={})", type);
            return;
        }

        String appointmentId = text(event, "appointmentId", "id");
        String patientId = text(event, "patientId", "patient_id");
        String doctorId = text(event, "doctorId", "doctor_id");
        String when = text(event, "startTime", "startsAt", "dateTime", "date");
        String suffix = when == null ? "" : " (" + when + ")";

        switch (kind) {
            case "BOOKED" -> {
                send(patientId, "APPOINTMENT_CONFIRMED", "Rendez-vous confirmé",
                        "Votre rendez-vous est confirmé" + suffix + ".", appointmentId);
                send(doctorId, "APPOINTMENT_NEW", "Nouveau rendez-vous",
                        "Un patient a réservé un rendez-vous" + suffix + ".", appointmentId);
            }
            case "CANCELLED" -> {
                send(patientId, "APPOINTMENT_CANCELLED", "Rendez-vous annulé",
                        "Le rendez-vous" + suffix + " a été annulé.", appointmentId);
                send(doctorId, "APPOINTMENT_CANCELLED", "Rendez-vous annulé",
                        "Un rendez-vous" + suffix + " a été annulé.", appointmentId);
            }
            case "RESCHEDULED" -> {
                send(patientId, "APPOINTMENT_RESCHEDULED", "Rendez-vous déplacé",
                        "Votre rendez-vous a été déplacé" + suffix + ".", appointmentId);
                send(doctorId, "APPOINTMENT_RESCHEDULED", "Rendez-vous déplacé",
                        "Un rendez-vous a été déplacé" + suffix + ".", appointmentId);
            }
            default -> log.warn("Type d'événement non géré : {}", kind);
        }
    }

    private void send(String userId, String type, String title, String message, String referenceId) {
        if (userId == null) {
            return;
        }
        notifications.create(userId, type, title, message, referenceId);
    }

    private static String detectKind(String type) {
        String source = (type == null ? "" : type).toLowerCase(Locale.ROOT);
        if (source.contains("resched") || source.contains("moved")) return "RESCHEDULED";
        if (source.contains("cancel")) return "CANCELLED";
        if (source.contains("book") || source.contains("creat") || source.contains("confirm")) return "BOOKED";
        return null;
    }

    private static String text(Map<String, Object> event, String... keys) {
        for (String key : keys) {
            Object value = event.get(key);
            if (value != null && !String.valueOf(value).isBlank()) {
                return String.valueOf(value);
            }
        }
        return null;
    }
}