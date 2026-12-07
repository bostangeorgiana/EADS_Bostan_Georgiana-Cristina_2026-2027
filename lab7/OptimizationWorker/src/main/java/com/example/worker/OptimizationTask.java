package com.example.worker;

import com.example.worker.OptimizationDto.OptimizationRequest;
import com.example.worker.OptimizationDto.OptimizationSolution;
import com.example.worker.OptimizationDto.ProgressEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OptimizationTask {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final VrpSolver solver;

    public OptimizationTask(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper, VrpSolver solver) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.solver = solver;
    }

    @Async("optimizationExecutor")
    public void run(OptimizationRequest request) {
        String thread = Thread.currentThread().getName();
        System.out.println("[" + thread + "] Incepe optimizarea pentru job " + request.jobId());

        for (int percent = 20; percent <= 80; percent += 20) {
            sleep(2000);
            sendProgress(request.jobId(), percent, "Optimizare in curs");
            System.out.println("[" + thread + "] Job " + request.jobId() + " -> " + percent + "%");
        }

        OptimizationSolution solution = solver.solve(request);
        sendProgress(request.jobId(), 100, "Optimizare terminata");
        kafkaTemplate.send("optimization-solutions", request.jobId(), jsonMapper.writeValueAsString(solution));
        System.out.println("[" + thread + "] Worker a trimis solutia pentru job " + request.jobId());
    }

    private void sendProgress(String jobId, int percent, String message) {
        ProgressEvent event = new ProgressEvent(jobId, percent, message);
        kafkaTemplate.send("optimization-progress", jobId, jsonMapper.writeValueAsString(event));
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}