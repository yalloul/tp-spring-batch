# TP Spring Batch avec Spring Boot

Ce projet Maven utilise Java 17, Spring Boot 4.1.2, Spring Batch et une base H2 en mémoire. Le job `clientJob` démarre avec l’application et exécute trois étapes.

| Étape | Fonctionnement |
| --- | --- |
| `importClientsStep` | Le `FlatFileItemReader` lit le CSV, `ClientProcessor` met les noms et prénoms en majuscules, et `JdbcBatchItemWriter` insère les clients dans H2 par lots de cinq. |
| `statisticsStep` | Un tasklet compte les lignes de `CLIENTS` via JPA et transmet `totalClients` au contexte du job. |
| `pdfReportStep` | Un tasklet lit ce total et écrit `rapport-clients.pdf` avec Apache PDFBox. |

Spring Boot configure le dépôt JDBC de Spring Batch, crée ses tables de suivi et lance le job au démarrage. Cela permet d’interroger les exécutions dans H2. Les noms et prénoms sont normalisés avec `Locale.ROOT` et les adresses du fichier de démonstration utilisent le domaine d’exemple `example.com`. [Configuration Spring Batch de Spring Boot 4.1](https://docs.spring.io/spring-boot/4.1/reference/io/spring-batch.html)

## 1. Lancer le projet

Dans IntelliJ IDEA, ouvrir `pom.xml`, choisir le JDK 17, puis lancer `SpringBatchTpApplication`. Utiliser le dossier du projet comme répertoire de travail.

Avec Maven depuis le Terminal de macOS, exécuter ces commandes dans le dossier `springBatchTp`.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn clean package
"$JAVA_HOME/bin/java" -jar target/springBatchTp-0.0.1-SNAPSHOT.jar
```

Laisser l’application tourner pendant la consultation de H2. Attendre le statut `COMPLETED` dans le terminal. Pour le CSV fourni, les logs affichent `Nombre total de clients : 3` et le chemin du PDF.

## 2. Vérifier l’import et le suivi dans H2

Ouvrir la [console H2](http://localhost:8080/h2-console/) et renseigner les champs manuellement.

| Champ | Valeur |
| --- | --- |
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:mem:testdb` |
| User Name | `sa` |
| Password | Laisser vide |

Exécuter les requêtes suivantes.

```sql
SELECT ID, NOM, PRENOM, EMAIL
FROM CLIENTS
ORDER BY ID;

SELECT i.JOB_NAME, e.STATUS, e.EXIT_CODE, e.START_TIME, e.END_TIME
FROM BATCH_JOB_EXECUTION e
JOIN BATCH_JOB_INSTANCE i ON i.JOB_INSTANCE_ID = e.JOB_INSTANCE_ID
ORDER BY e.JOB_EXECUTION_ID DESC;

SELECT STEP_NAME, STATUS, READ_COUNT, WRITE_COUNT, COMMIT_COUNT, ROLLBACK_COUNT
FROM BATCH_STEP_EXECUTION
ORDER BY STEP_EXECUTION_ID;
```

La première requête affiche trois clients. La deuxième confirme que `clientJob` est `COMPLETED`. La troisième doit afficher les trois étapes `COMPLETED`, dont trois lectures et trois écritures pour `importClientsStep`. La base se réinitialise au redémarrage du processus.

## 3. Ouvrir le rapport ou essayer un autre fichier

Le rapport se trouve dans le dossier où l’application a été lancée. Il contient le nombre de lignes réellement présentes dans `CLIENTS` après l’import.

Le CSV embarqué se trouve dans `src/main/resources/clients.csv`. Chaque ligne contient `nom,prenom,email`, séparés par des virgules. Le fichier est en UTF-8 et ne comporte pas d’en-tête. Pour utiliser un autre fichier et un autre chemin de sortie, arrêter l’application avec **Ctrl+C** puis la relancer comme suit, en remplaçant le chemin du CSV.

```bash
"$JAVA_HOME/bin/java" -jar target/springBatchTp-0.0.1-SNAPSHOT.jar \
  --app.batch.input=file:/chemin/vers/clients.csv \
  --app.batch.report=rapports/rapport-clients.pdf
```

Une ligne mal formée met l’étape d’import en échec. Le lot en cours est annulé et les lots déjà validés restent dans H2. Le job n’exécute alors ni les statistiques ni la génération du PDF. Un rapport déjà présent à l’emplacement de sortie reste disponible comme résultat d’un lancement précédent.

## Résultats vérifiés

| Entrée | Résultat constaté |
| --- | --- |
| CSV fourni, trois clients | Trois écritures, trois étapes terminées et rapport indiquant trois clients. |
| CSV de sept clients | Sept écritures réparties sur deux lots, accents conservés et rapport indiquant sept clients. |
| Ligne incomplète au deuxième lot | Cinq clients restent en base, le deuxième lot est annulé et le job se termine avec le statut `FAILED` avant les statistiques et le rapport. |
