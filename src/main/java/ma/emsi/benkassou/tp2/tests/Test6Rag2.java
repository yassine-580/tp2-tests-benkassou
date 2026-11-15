package ma.emsi.benkassou.tp2.tests;

import java.nio.file.Files;
import java.nio.file.Path;

public class Test6Rag2 {
    public static void main(String[] args) {
        String nomDocument = args.length == 0 ? "langchain4j.pdf" : args[0];
        if (!Files.isRegularFile(Path.of(nomDocument))) {
            throw new IllegalStateException("Placez le PDF du cours à la racine : " + nomDocument);
        }
        Assistant assistant = Test5Rag1.creerAssistant(nomDocument, Gemini.chat());
        Conversation.dialoguer(assistant);
    }
}
