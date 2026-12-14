package ma.formation.batch.springbatchtp.statistiques;

import ma.formation.batch.springbatchtp.dao.ClientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

@Component
public class StatisticsTasklet implements Tasklet {

    public static final String TOTAL_CLIENTS = "totalClients";

    private static final Logger log = LoggerFactory.getLogger(StatisticsTasklet.class);

    private final ClientRepository clients;

    public StatisticsTasklet(ClientRepository clients) {
        this.clients = clients;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        long total = clients.count();
        contribution.getStepExecution().getExecutionContext().putLong(TOTAL_CLIENTS, total);
        log.info("Nombre total de clients : {}", total);
        return RepeatStatus.FINISHED;
    }
}
