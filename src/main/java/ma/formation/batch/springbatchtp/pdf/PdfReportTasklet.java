package ma.formation.batch.springbatchtp.pdf;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import ma.formation.batch.springbatchtp.statistiques.StatisticsTasklet;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PdfReportTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(PdfReportTasklet.class);

    private final Path rapport;

    public PdfReportTasklet(@Value("${app.batch.report}") String chemin) {
        this.rapport = Path.of(chemin).toAbsolutePath().normalize();
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws IOException {
        long total = contribution.getStepExecution().getJobExecution().getExecutionContext()
                .getLong(StatisticsTasklet.TOTAL_CLIENTS);

        Files.createDirectories(rapport.getParent());
        Path temporaire = Files.createTempFile(rapport.getParent(), "rapport-clients-", ".tmp");
        try {
            ecrirePdf(temporaire, total);
            try {
                Files.move(temporaire, rapport, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaire, rapport, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaire);
        }

        log.info("Rapport PDF généré : {}", rapport);
        return RepeatStatus.FINISHED;
    }

    private void ecrirePdf(Path fichier, long total) throws IOException {
        try (PDDocument document = new PDDocument()) {
            document.getDocumentInformation().setTitle("Rapport d’import des clients");
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream contenu = new PDPageContentStream(document, page)) {
                contenu.setNonStrokingColor(0.10f, 0.19f, 0.28f);
                contenu.beginText();
                contenu.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 26);
                contenu.newLineAtOffset(64, 736);
                contenu.showText("Rapport d’import des clients");
                contenu.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 14);
                contenu.newLineAtOffset(0, -49);
                contenu.showText("Nombre total de clients : " + total);
                contenu.endText();

                contenu.setStrokingColor(0.60f, 0.68f, 0.73f);
                contenu.moveTo(64, 711);
                contenu.lineTo(531, 711);
                contenu.stroke();
            }
            document.save(fichier.toFile());
        }
    }
}
