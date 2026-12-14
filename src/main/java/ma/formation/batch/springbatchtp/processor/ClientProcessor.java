package ma.formation.batch.springbatchtp.processor;

import java.util.Locale;

import ma.formation.batch.springbatchtp.model.Client;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class ClientProcessor implements ItemProcessor<Client, Client> {

    @Override
    public Client process(Client client) {
        String nom = client.getNom().strip();
        String prenom = client.getPrenom().strip();
        String email = client.getEmail().strip();
        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
            throw new IllegalArgumentException("Le nom, le prénom et l’adresse électronique sont requis.");
        }

        return new Client(nom.toUpperCase(Locale.ROOT), prenom.toUpperCase(Locale.ROOT), email);
    }
}
