package com.example.vros.optimization.internal;

import com.example.vros.optimization.internal.OptimizationDto.ProgressEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ProgressConsumer {

    private final JsonMapper jsonMapper;
    private final OptimizationJobStore jobStore;
    private final SimpMessagingTemplate messagingTemplate;

    public ProgressConsumer(JsonMapper jsonMapper, OptimizationJobStore jobStore,
                            SimpMessagingTemplate messagingTemplate) {
        this.jsonMapper = jsonMapper;
        this.jobStore = jobStore;
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(topics = KafkaConfig.PROGRESS_TOPIC, groupId = "vros")
    public void receive(String message) {
        ProgressEvent event = jsonMapper.readValue(message, ProgressEvent.class);
        jobStore.updateStatus(event.jobId(), "RUNNING", event.percent() + "% - " + event.message());
        messagingTemplate.convertAndSend("/topic/progress", message);
        System.out.println("VROS a trimis pe WebSocket: job " + event.jobId() + " -> " + event.percent() + "%");
    }
}