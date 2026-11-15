package ma.emsi.benkassou.tp2.tests;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.model.google.genai.GoogleGenAiEmbeddingModel;
import dev.langchain4j.model.google.genai.GoogleGenAiEmbeddingModel.TaskTypeEnum;
import dev.langchain4j.store.embedding.CosineSimilarity;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

public class Test4Embeddings {
    private record Couple(String premiere, String seconde) {}

    private static final List<Couple> COUPLES = List.of(
            new Couple("Le chat dort sur le canapé.", "Le félin fait la sieste sur le sofa."),
            new Couple("La porte est ouverte.", "La porte est fermée."),
            new Couple("Où passe le tramway ?", "À quel arrêt puis-je prendre le tram ?"),
            new Couple("Il pleut à Rabat.", "Le Java est un langage de programmation."),
            new Couple("Un repas coûte dix euros.", "Le prix du déjeuner est de 10 EUR."),
            new Couple("Je suis arrivé en retard.", "Le train est parti à l'heure.")
    );

    public static void main(String[] args) {
        boolean localUniquement = args.length > 0 && "--local".equals(args[0]);
        EmbeddingModel local = new BgeSmallEnV15QuantizedEmbeddingModel();
        EmbeddingModel google = localUniquement ? null : GoogleGenAiEmbeddingModel.builder()
                .apiKey(Gemini.apiKey())
                .modelName("gemini-embedding-001")
                .taskType(TaskTypeEnum.SEMANTIC_SIMILARITY)
                .timeout(Duration.ofSeconds(15))
                .build();

        for (Couple couple : COUPLES) {
            System.out.printf("%s%n%s%n", couple.premiere(), couple.seconde());
            System.out.printf(Locale.ROOT, "BGE : %.4f%n", similitude(local, couple));
            if (google != null) {
                System.out.printf(Locale.ROOT, "Gemini : %.4f%n", similitude(google, couple));
            }
            System.out.println();
        }
    }

    private static double similitude(EmbeddingModel modele, Couple couple) {
        return CosineSimilarity.between(modele.embed(couple.premiere()).content(),
                modele.embed(couple.seconde()).content());
    }
}
