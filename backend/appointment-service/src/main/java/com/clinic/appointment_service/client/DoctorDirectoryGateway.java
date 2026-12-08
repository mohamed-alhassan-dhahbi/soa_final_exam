package com.clinic.appointment_service.client;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Appelle l'annuaire des médecins derrière un Circuit Breaker Resilience4j (instance "doctorDirectory").
 * <ul>
 *   <li>Annuaire disponible : le médecin est vérifié.</li>
 *   <li>Médecin inconnu (404) : refus, ce n'est pas une panne.</li>
 *   <li>Annuaire en panne, lent ou circuit ouvert : repli (fallback) en mode dégradé,
 *       la réservation continue (le créneau appartient déjà au médecin dans notre base).</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DoctorDirectoryGateway {

    public enum DoctorCheck { VERIFIED, DEGRADED }

    private final DoctorDirectoryClient client;

    @CircuitBreaker(name = "doctorDirectory", fallbackMethod = "directoryUnavailable")
    public DoctorCheck verify(UUID doctorId) {
        client.getDoctor(doctorId);
        return DoctorCheck.VERIFIED;
    }

    // Même signature que verify() + le Throwable ; la variante la plus précise est choisie.
    @SuppressWarnings("unused")
    private DoctorCheck directoryUnavailable(UUID doctorId, FeignException.NotFound e) {
        throw new IllegalArgumentException("Doctor not found or not verified: " + doctorId);
    }

    @SuppressWarnings("unused")
    private DoctorCheck directoryUnavailable(UUID doctorId, Throwable t) {
        log.warn("Doctor directory unavailable ({}): booking continues in degraded mode for doctor {}",
                t.getClass().getSimpleName(), doctorId);
        return DoctorCheck.DEGRADED;
    }
}
