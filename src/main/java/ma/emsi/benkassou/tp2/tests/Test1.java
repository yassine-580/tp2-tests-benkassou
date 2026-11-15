package ma.emsi.benkassou.tp2.tests;

import dev.langchain4j.model.chat.ChatModel;

public class Test1 {
    static final String QUESTION = "Quelle est la capitale du Maroc ?";

    public static void main(String[] args) {
        ChatModel model = Gemini.chat();
        if (args.length > 0) {
            poser(model, String.join(" ", args));
            return;
        }

        poser(model, QUESTION);
        poser(model, "Quelle heure est-il actuellement à Casablanca ?");
        poser(model, "Bonjour, je m'appelle Yassine Benkassou.");
        poser(model, "Quel est mon nom ?");
    }

    private static void poser(ChatModel model, String question) {
        System.out.println("Question : " + question);
        System.out.println("Réponse : " + model.chat(question));
    }
}
