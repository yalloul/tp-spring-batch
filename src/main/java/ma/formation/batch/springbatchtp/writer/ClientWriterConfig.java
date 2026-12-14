package ma.formation.batch.springbatchtp.writer;

import javax.sql.DataSource;

import ma.formation.batch.springbatchtp.model.Client;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ClientWriterConfig {

    @Bean
    JdbcBatchItemWriter<Client> clientWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Client>()
                .dataSource(dataSource)
                .sql("INSERT INTO CLIENTS (nom, prenom, email) VALUES (:nom, :prenom, :email)")
                .beanMapped()
                .build();
    }
}
