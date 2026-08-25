package com.duoc.batch_demo.advanced;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class JobCompletionListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        System.out.println(">>> [BANCO XYZ] Iniciando Job: " + 
                jobExecution.getJobInstance().getJobName() + " (ID: " + jobExecution.getJobId() + ")");
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        LocalDateTime startTime = jobExecution.getStartTime();
        LocalDateTime endTime = jobExecution.getEndTime();
        
        long duracion = 0;
        if (startTime != null && endTime != null) {
            duracion = Duration.between(startTime, endTime).toMillis();
        }

        System.out.println("<<< [BANCO XYZ] Finalizado Job: " + 
                jobExecution.getJobInstance().getJobName() + " | Estado: " + 
                jobExecution.getStatus() + " | Tiempo total: " + duracion + " ms");
    }
}