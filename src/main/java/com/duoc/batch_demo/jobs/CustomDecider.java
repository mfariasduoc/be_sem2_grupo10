package com.duoc.batch_demo.jobs;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.stereotype.Component;

@Component
public class CustomDecider implements JobExecutionDecider {

    @Override
    public FlowExecutionStatus decide(JobExecution jobExecution, StepExecution stepExecution) {
        if (stepExecution != null && stepExecution.getFailureExceptions().isEmpty()) {
            return new FlowExecutionStatus("COMPLETED");
        }
        return new FlowExecutionStatus("FAILED");
    }
}