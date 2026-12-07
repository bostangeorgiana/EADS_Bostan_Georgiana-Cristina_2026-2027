package com.example.worker;

import com.example.worker.OptimizationDto.OptimizationAck;
import com.example.worker.OptimizationDto.OptimizationRequest;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OptimizationRequestConsumer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final OptimizationTask task;

    public OptimizationRequestConsumer(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper,
                                       OptimizationTask task) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.task = task;
    }

    @KafkaListener(topics = "optimization-requests", groupId = "optimization-worker")
    public void receive(String message, @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {
        OptimizationRequest request = jsonMapper.readValue(message, OptimizationRequest.class);
        System.out.println("Worker a primit job " + request.jobId() + " din partitia " + partition);

        if (request.vehicles() == null || request.vehicles().isEmpty() || request.depotLatitude() == null) {
            throw new IllegalArgumentException("Scenariul " + request.scenarioId() + " nu are vehicule");
        }

        OptimizationAck ack = new OptimizationAck(request.jobId(), "RECEIVED",
                "Worker a primit scenariul " + request.scenarioId());
        kafkaTemplate.send("optimization-acks", request.jobId(), jsonMapper.writeValueAsString(ack));

        task.run(request);
        System.out.println("Worker e liber pentru urmatorul mesaj (job " + request.jobId() + " ruleaza in fundal)");
    }
}