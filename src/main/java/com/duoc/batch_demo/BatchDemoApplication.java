package com.duoc.batch_demo;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BatchDemoApplication implements CommandLineRunner {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("transaccionesJob")
    private Job transaccionesJob;

    @Autowired
    @Qualifier("interesesJob")
    private Job interesesJob;

    @Autowired
    @Qualifier("cuentasAnualesJob")
    private Job cuentasAnualesJob;

    public static void main(String[] args) {
        SpringApplication.run(BatchDemoApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== INICIANDO PROCESAMIENTO BATCH BANCO XYZ ===");

        JobParameters params1 = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();
        jobLauncher.run(transaccionesJob, params1);

        JobParameters params2 = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis() + 1)
                .toJobParameters();
        jobLauncher.run(interesesJob, params2);

        JobParameters params3 = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis() + 2)
                .toJobParameters();
        jobLauncher.run(cuentasAnualesJob, params3);

        System.out.println("=== PROCESAMIENTO FINALIZADO ===");
    }
}