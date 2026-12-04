package com.clinic.appointment_service.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** Création automatique des topics au démarrage. */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic appointmentTopic(@Value("${app.kafka.topics.appointments}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic doctorValidatedTopic(@Value("${app.kafka.topics.doctor-validated}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }
}
