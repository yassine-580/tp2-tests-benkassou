package ma.emsi.benkassou.tp2.tests;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.Arrays;

public class Test5Rag1 {
    private static final String QUESTION = "Comment s'appelle le chat de Pierre ?";

    public static void main(String[] args) {
        ChatModel model = Gemini.chat();
        if (args.length == 0) {
            System.out.println(QUESTION);
            System.out.println("Sans RAG : " + model.chat(QUESTION));
        }
        Assistant assistant = creerAssistant("infos.txt", model);
        if (args.length > 0) {
            poser(assistant, String.join(" ", Arrays.asList(args)));
        } else {
            poser(assistant, QUESTION);
            poser(assistant, "Pierre appelle son chat. Qu'est-ce qu'il pourrait dire ?");
        }
    }

    static Assistant creerAssistant(String nomDocument, ChatModel model) {
        Document document = FileSystemDocumentLoader.loadDocument(nomDocument);
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        EmbeddingStoreIngestor.ingest(document, embeddingStore);

        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .contentRetriever(EmbeddingStoreContentRetriever.from(embeddingStore))
                .build();
        return assistant;
    }

    private static void poser(Assistant assistant, String question) {
        System.out.println(question);
        String reponse = assistant.chat(question);
        System.out.println("Avec RAG : " + reponse);
    }
}
