# TP Spring Batch avec Spring Boot

Ce projet Maven utilise Java 17, Spring Boot 4.1.2, Spring Batch et une base H2 en mémoire. Le job `clientJob` démarre avec l’application et exécute trois étapes.

| Étape | Fonctionnement |
| --- | --- |
| `importClientsStep` | Le `FlatFileItemReader` lit le CSV, `ClientProcessor` met les noms et prénoms en majuscules, et `JdbcBatchItemWriter` insère les clients dans H2 par lots de cinq. |
| `statisticsStep` | Un tasklet compte les lignes de `CLIENTS` via JPA et transmet `totalClients` au contexte du job. |
| `pdfReportStep` | Un tasklet lit ce total et écrit `rapport-clients.pdf` avec Apache PDFBox. |

Spring Boot configure le dépôt JDBC de Spring Batch, crée ses tables de suivi et lance le job au démarrage. Cela permet d’interroger les exécutions dans H2. Les noms et prénoms sont normalisés avec `Locale.ROOT` et les adresses du fichier de démonstration utilisent le domaine d’exemple `example.com`. [Configuration Spring Batch de Spring Boot 4.1](https://docs.spring.io/spring-boot/4.1/reference/io/spring-batch.html)
