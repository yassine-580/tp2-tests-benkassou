package ma.emsi.benkassou.tp2.tests;

import dev.langchain4j.service.SystemMessage;

public interface AssistantMeteo {
    @SystemMessage("""
            Réponds en français, y compris aux questions générales.
            Pour une prévision de pluie, utilise l'outil et indique si le résultat est indisponible.
            Utilise les coordonnées fournies ou l'outil de géolocalisation lorsqu'il est disponible.
            """)
    String chat(String question);
}
