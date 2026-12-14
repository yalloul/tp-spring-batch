package ma.formation.batch.springbatchtp.config;

import ma.formation.batch.springbatchtp.model.Client;
import ma.formation.batch.springbatchtp.pdf.PdfReportTasklet;
import ma.formation.batch.springbatchtp.processor.ClientProcessor;
import ma.formation.batch.springbatchtp.statistiques.StatisticsTasklet;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.ExecutionContextPromotionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
public class BatchConfig {

    @Bean
    Job clientJob(JobRepository jobRepository, Step importClientsStep, Step statisticsStep, Step pdfReportStep) {
        return new JobBuilder("clientJob", jobRepository)
                .start(importClientsStep)
                .next(statisticsStep)
                .next(pdfReportStep)
                .build();
    }

    @Bean
    Step importClientsStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                           FlatFileItemReader<Client> clientReader, ClientProcessor processor,
                           JdbcBatchItemWriter<Client> clientWriter) {
        return new StepBuilder("importClientsStep", jobRepository)
                .<Client, Client>chunk(5)
                .transactionManager(transactionManager)
                .reader(clientReader)
                .processor(processor)
                .writer(clientWriter)
                .build();
    }

    @Bean
    ExecutionContextPromotionListener statisticsPromotionListener() {
        ExecutionContextPromotionListener listener = new ExecutionContextPromotionListener();
        listener.setKeys(new String[] {StatisticsTasklet.TOTAL_CLIENTS});
        return listener;
    }

    @Bean
    Step statisticsStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                        StatisticsTasklet tasklet, ExecutionContextPromotionListener statisticsPromotionListener) {
        return new StepBuilder("statisticsStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .listener(statisticsPromotionListener)
                .build();
    }

    @Bean
    Step pdfReportStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, PdfReportTasklet tasklet) {
        return new StepBuilder("pdfReportStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .build();
    }
}
