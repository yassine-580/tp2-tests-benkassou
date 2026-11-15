package ma.emsi.benkassou.tp2.tests;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;

import java.util.Map;

public class Test3Traducteur {
    public static void main(String[] args) {
        ChatModel model = Gemini.chat();
        String phrase = "Le train pour Casablanca part dans dix minutes.";

        PromptTemplate anglais = PromptTemplate.from("Traduis en anglais. Réponds avec la traduction seule : {{texte}}");
        Prompt premier = anglais.apply(Map.of("texte", phrase));
        System.out.println(model.chat(premier.text()));

        PromptTemplate langueAuChoix = PromptTemplate.from(
                "Traduis en {{langue}}. Réponds avec la traduction seule : {{texte}}");
        Prompt second = langueAuChoix.apply(Map.of("langue", "arabe", "texte", phrase));
        System.out.println(model.chat(second.text()));
    }
}
