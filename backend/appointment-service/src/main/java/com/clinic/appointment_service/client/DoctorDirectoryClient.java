package com.clinic.appointment_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Client Feign vers doctor-directory-service.
 * Pas d'URL fixe : le nom du service est résolu via Eureka (avec répartition de charge).
 * Endpoint public : seuls les médecins vérifiés et actifs sont retournés (404 sinon).
 */
@FeignClient(name = "doctor-directory-service")
public interface DoctorDirectoryClient {

    @GetMapping("/api/directory/doctors/{id}")
    DoctorSummary getDoctor(@PathVariable("id") UUID id);

    /** Sous-ensemble des champs retournés par l'annuaire (les autres sont ignorés). */
    record DoctorSummary(UUID id, String firstName, String lastName) {
    }
}
