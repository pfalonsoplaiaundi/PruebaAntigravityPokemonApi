package com.example.demo.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class CacheSyncTask implements CommandLineRunner {

    private final PokemonService pokemonService;

    public CacheSyncTask(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    @Override
    public void run(String... args) throws Exception {
        // Sync first 100 pokemon in background on startup
        CompletableFuture.runAsync(() -> {
            try {
                System.out.println("Starting background cache sync...");
                // Pre-fetch first 151 pokemon (Gen 1) to make initial filters useful
                for (int p = 1; p <= 16; p++) {
                    pokemonService.getPokemons(p, 10);
                }
                System.out.println("Background cache sync completed for Generation 1.");
            } catch (Exception e) {
                System.err.println("Cache sync failed: " + e.getMessage());
            }
        });
    }
}
