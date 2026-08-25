package com.duoc.batch_demo.config;

import com.duoc.batch_demo.advanced.FileVerificationSkipper;
import com.duoc.batch_demo.advanced.JobCompletionListener;
import com.duoc.batch_demo.advanced.TransaccionSkipListener;
import com.duoc.batch_demo.model.InteresCuenta;
import com.duoc.batch_demo.processor.InteresItemProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.task.TaskExecutor;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.SQLException;

@Configuration
public class InteresesJobConfig {

    @Bean
    public TaskExecutor taskExecutorIntereses() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(3);
        executor.setThreadNamePrefix("batch-thread-intereses-");
        executor.initialize();
        return executor;
    }

    @Bean
    @StepScope
    public FlatFileItemReader<InteresCuenta> interesesReader() {
        Resource resource = new ClassPathResource("data/intereses.csv");
        String delimitadorDetectado = detectarDelimitador(resource);

        return new FlatFileItemReaderBuilder<InteresCuenta>()
                .name("interesesReader")
                .resource(resource)
                .delimited()
                .delimiter(delimitadorDetectado)
                .names("cuentaId", "nombre", "saldoOriginal", "edad", "tipo")
                .linesToSkip(1)
                .targetType(InteresCuenta.class)
                .saveState(false) // Requerido para multithreading seguro (thread-safe)
                .build();
    }

    private String detectarDelimitador(Resource resource) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String primeraLinea = br.readLine();
            if (primeraLinea != null) {
                if (primeraLinea.contains(";")) return ";";
                if (primeraLinea.contains("\t")) return "\t";
                if (primeraLinea.contains("|")) return "|";
                if (primeraLinea.contains(".")) return ".";
            }
        } catch (Exception e) {
            // aqui si no se puede leer, usara el delimitador por defecto
        }
        return ","; // por defecto sera una coma
    }

    @Bean
    public JdbcBatchItemWriter<InteresCuenta> interesesWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<InteresCuenta>()
                .sql("INSERT INTO intereses_procesados (cuenta_id, nombre, saldo_original, interes_aplicado, saldo_final, tipo) VALUES (:cuentaId, :nombre, :saldoOriginal, :interesAplicado, :saldoFinal, :tipo)")
                .dataSource(dataSource)
                .beanMapped()
                .build();
    }

    @Bean
    public Step interesesStep(JobRepository jobRepository, 
                               JdbcTransactionManager transactionManager, 
                               FlatFileItemReader<InteresCuenta> interesesReader,
                               JdbcBatchItemWriter<InteresCuenta> interesesWriter,
                               FileVerificationSkipper skipPolicy,
                               TransaccionSkipListener skipListener) {
        return new StepBuilder("interesesStep", jobRepository)
                .<InteresCuenta, InteresCuenta>chunk(5, transactionManager)
                .reader(interesesReader)
                .processor(new InteresItemProcessor())
                .writer(interesesWriter)
                .taskExecutor(taskExecutorIntereses())
                .faultTolerant()
                .skipPolicy(skipPolicy)
                .retry(SQLException.class)
                .retryLimit(3)
                .listener(skipListener)
                .build();
    }

    @Bean
    public Job interesesJob(JobRepository jobRepository, 
                           Step interesesStep, 
                           JobCompletionListener jobCompletionListener) {
        return new JobBuilder("interesesJob", jobRepository)
                .listener(jobCompletionListener)
                .start(interesesStep)
                .build();
    }
}