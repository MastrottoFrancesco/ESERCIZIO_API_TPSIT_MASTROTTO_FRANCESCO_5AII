package api;

import com.google.gson.Gson;
import model.PokemonApiResponse;
import model.PokemonInfo;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class API {
    private final HttpClient client;
    private final Gson gson;
    private final String baseURL = "https://pokeapi.co/api/v2/";

    public API() {
        this.client = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    public PokemonInfo getPokemon(String nameOrId) throws IOException, InterruptedException {
        String normalized = nameOrId.trim().toLowerCase();
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(baseURL + "pokemon/" + normalized))
                .build();

        HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Errore HTTP " + response.statusCode() + " per '" + normalized + "'");
        }

        PokemonApiResponse apiResponse = gson.fromJson(response.body(), PokemonApiResponse.class);
        return apiResponse.toPokemonInfo();
    }
}