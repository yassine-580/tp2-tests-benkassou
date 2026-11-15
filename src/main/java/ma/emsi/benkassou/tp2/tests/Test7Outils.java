package ma.emsi.benkassou.tp2.tests;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;

public class Test7Outils {
    public static void main(String[] args) {
        ChatModel model = Gemini.chat("gemini-3.5-flash", Boolean.parseBoolean(System.getenv("LC4J_LOG_REQUESTS")));
        AssistantMeteo assistant =
          AiServices.builder(AssistantMeteo.class)
                    .chatModel(model)
                    .chatMemory(MessageWindowChatMemory.withMaxMessages(20)) // L'utilisation des outils génère des messages
                    .tools(new MeteoTool())  // Ajout de l'outil
                    .build();

        Conversation.dialoguer(assistant::chat);
    }
}
