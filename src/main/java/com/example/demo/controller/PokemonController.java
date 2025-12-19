package com.example.demo.controller;

import com.example.demo.dto.PokemonXml;
import com.example.demo.service.PokemonService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pokemon")
public class PokemonController {

    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    @GetMapping(value = "/xml", produces = MediaType.APPLICATION_XML_VALUE)
    public PokemonXml getPokemonsXml(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "10") int size,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String name,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String type,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String region,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer minH,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer maxH,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer minW,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer maxW) {
        return pokemonService.getPokemons(page, size, name, type, region, minH, maxH, minW, maxW);
    }

    @GetMapping(value = "/xml/{id}", produces = MediaType.APPLICATION_XML_VALUE)
    public com.example.demo.dto.PokemonDetailDto getPokemonDetail(
            @org.springframework.web.bind.annotation.PathVariable int id) {
        return pokemonService.getPokemonDetail(id);
    }

    @GetMapping("/max-pages")
    public int getMaxPages(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "10") int size,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String name,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String type,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String region,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer minH,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer maxH,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer minW,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer maxW) {
        return pokemonService.getMaxPages(size, name, type, region, minH, maxH, minW, maxW);
    }

    @GetMapping("/filter-options")
    public java.util.Map<String, java.util.List<String>> getFilterOptions() {
        return pokemonService.getFilterOptions();
    }
}
