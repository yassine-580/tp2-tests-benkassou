package ma.emsi.benkassou.tp2.tests;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.google.genai.GoogleGenAiTokenUsage;
import dev.langchain4j.model.output.TokenUsage;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Test2Couts {
    // Tarifs standard indicatifs du texte pour Gemini 3.5 Flash-Lite, en USD par million.
    private static final BigDecimal ENTREE = new BigDecimal("0.30");
    private static final BigDecimal SORTIE = new BigDecimal("2.50");

    public static void main(String[] args) {
        String question = args.length == 0 ? Test1.QUESTION : String.join(" ", args);
        ChatModel model = Gemini.chat("gemini-3.5-flash-lite", false);
        ChatResponse response = model.chat(UserMessage.from(question));
        System.out.println("Question : " + question);
        System.out.println("Réponse : " + response.aiMessage().text());

        TokenUsage usage = response.tokenUsage();
        if (usage == null || usage.inputTokenCount() == null || usage.outputTokenCount() == null) {
            System.out.println("L'API n'a pas communiqué les deux compteurs de tokens.");
            return;
        }

        int in = usage.inputTokenCount();
        int out = usage.outputTokenCount();
        System.out.printf("Tokens en entrée : %d%nTokens en sortie : %d%n", in, out);

        int raisonnement = usage instanceof GoogleGenAiTokenUsage google && google.thoughtsTokenCount() != null
                ? google.thoughtsTokenCount() : 0;
        System.out.println("Tokens de raisonnement facturés en sortie : " + raisonnement);

        BigDecimal cout = ENTREE.multiply(BigDecimal.valueOf(in))
                .add(SORTIE.multiply(BigDecimal.valueOf((long) out + raisonnement))).movePointLeft(6);
        System.out.println("Estimation au tarif Gemini 3.5 Flash-Lite : " + cout.toPlainString() + " USD");
        if (cout.signum() > 0) {
            System.out.println("Requêtes entières pour 1 USD : "
                    + BigDecimal.ONE.divide(cout, 0, RoundingMode.DOWN).toPlainString());
        }
    }
}
