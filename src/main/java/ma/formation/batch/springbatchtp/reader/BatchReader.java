package ma.formation.batch.springbatchtp.reader;

import ma.formation.batch.springbatchtp.model.Client;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration(proxyBeanMethods = false)
public class BatchReader {

    @Bean
    @StepScope
    FlatFileItemReader<Client> clientReader(@Value("${app.batch.input}") Resource input) {
        return new FlatFileItemReaderBuilder<Client>()
                .name("clientReader")
                .resource(input)
                .delimited()
                .names("nom", "prenom", "email")
                .fieldSetMapper(fields -> new Client(fields.readString("nom"),
                        fields.readString("prenom"), fields.readString("email")))
                .build();
    }
}
