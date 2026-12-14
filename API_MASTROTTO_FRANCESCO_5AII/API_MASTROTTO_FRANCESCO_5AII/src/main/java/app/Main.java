package app;

import api.API;
import SQL.PokemonRepository;
import model.PokemonInfo;

import java.io.IOException;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        API api = new API();
        PokemonRepository repository = new PokemonRepository("pokedex.db");
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== POKÉDEX CON CACHE SQLITE ===");

        while (true) {
            System.out.print("\nInserisci nome o ID Pokémon (o 'esci'): ");
            if (!scanner.hasNextLine()) break;

            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;
            if (input.equalsIgnoreCase("esci")) break;

            Optional<PokemonInfo> cached = repository.findByNameOrId(input);

            if (cached.isPresent()) {
                System.out.println("[DB LOCALE] Trovato in SQLite:");
                System.out.println(cached.get());
            } else {
                System.out.println("[POKEAPI] Non presente in SQLite, interrogo la rete...");
                try {
                    PokemonInfo fetched = api.getPokemon(input);
                    repository.save(fetched);
                    System.out.println("[SALVATO] Salvato su SQLite per le prossime ricerche:");
                    System.out.println(fetched);
                } catch (IOException e) {
                    System.err.println("Impossibile recuperare il Pokémon: " + e.getMessage());
                    Thread.sleep(50);
                }
            }
        }

        scanner.close();
    }
}
