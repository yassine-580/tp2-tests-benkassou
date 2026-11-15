package ma.emsi.benkassou.tp2.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class MeteoTool {
    private static final int SEUIL_PLUIE = 50;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper json = new ObjectMapper();

    @Tool("Indique si de la pluie est prévue au moins un jour du séjour, aux coordonnées données. "
            + "Le premier jour est exprimé en nombre de jours à partir d'aujourd'hui.")
    public boolean isPluiePrevue(@P("Latitude en degrés décimaux") double latitude,
                                 @P("Longitude en degrés décimaux") double longitude,
                                 @P("Décalage du départ. 0 pour aujourd'hui, 1 pour demain") int debut,
                                 @P("Nombre de jours du séjour, jour de départ compris") int duree) {
        if (!Double.isFinite(latitude) || Math.abs(latitude) > 90
                || !Double.isFinite(longitude) || Math.abs(longitude) > 180) {
            throw new IllegalArgumentException("Coordonnées invalides.");
        }
        if (debut < 0 || debut > 15 || duree < 1 || duree > 16 - debut) {
            throw new IllegalArgumentException("La prévision doit être comprise dans les 16 prochains jours.");
        }
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude
                + "&longitude=" + longitude
                + "&daily=precipitation_probability_max&timezone=auto&forecast_days=" + (debut + duree);
        JsonNode probabilites = get(url).path("daily").path("precipitation_probability_max");
        boolean manqueDonnees = false;
        for (int jour = debut; jour < debut + duree; jour++) {
            JsonNode valeur = probabilites.path(jour);
            if (!valeur.isNumber()) {
                manqueDonnees = true;
            } else if (valeur.asInt() >= SEUIL_PLUIE) {
                return true;
            }
        }
        if (manqueDonnees) {
            throw new IllegalStateException("Open-Meteo ne couvre pas toutes les dates du séjour.");
        }
        return false;
    }

    @Tool("Trouve la latitude et la longitude d'une ville. Indique son nom en anglais. "
            + "Précise éventuellement le pays en anglais après une virgule, par ex. Rabat,Morocco.")
    public double[] coordonnees(@P("Nom de ville, éventuellement suivi d'une virgule et du pays") String lieu) {
        String[] morceaux = lieu.split(",", 2);
        String ville = morceaux[0].strip();
        String pays = morceaux.length == 2 ? morceaux[1].strip() : "";
        if (ville.length() < 2) {
            throw new IllegalArgumentException("Indiquez un nom de ville.");
        }

        String requete = URLEncoder.encode(ville, StandardCharsets.UTF_8);
        JsonNode resultats = get("https://geocoding-api.open-meteo.com/v1/search?name=" + requete
                + "&count=25&language=en&format=json").path("results");
        for (JsonNode resultat : resultats) {
            if ((pays.isEmpty() || pays.equalsIgnoreCase(resultat.path("country").asText()))
                    && resultat.path("latitude").isNumber() && resultat.path("longitude").isNumber()) {
                return new double[]{resultat.path("latitude").asDouble(), resultat.path("longitude").asDouble()};
            }
        }
        throw new IllegalArgumentException("Aucune ville correspondante : " + lieu);
    }

    private JsonNode get(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15)).build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("Erreur Open-Meteo HTTP " + response.statusCode());
            }
            return json.readTree(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Requête météo interrompue.", e);
        } catch (IOException e) {
            throw new IllegalStateException("Open-Meteo est inaccessible.", e);
        }
    }
}
