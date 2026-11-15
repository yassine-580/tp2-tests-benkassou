package ma.emsi.benkassou.tp2.tests;

import java.util.Scanner;

final class Conversation {
    private Conversation() {
    }

    static void dialoguer(Assistant assistant) {
        try (Scanner clavier = new Scanner(System.in)) {
            System.out.println("Saisissez une question ou « quit » pour terminer.");
            while (clavier.hasNextLine()) {
                String question = clavier.nextLine().strip();
                if ("quit".equalsIgnoreCase(question)) {
                    break;
                }
                if (!question.isBlank()) {
                    System.out.println("Réponse : " + assistant.chat(question));
                }
            }
        }
    }
}
