package com.example.demo.controller;

import com.example.demo.dto.PokemonDto;
import com.example.demo.dto.PokemonXml;
import com.example.demo.service.PokemonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PokemonController.class)
class PokemonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PokemonService pokemonService;

    @Test
    void getPokemonsXml_ShouldReturnValidXml() throws Exception {
        // Given
        PokemonDto p1 = new PokemonDto(1, "grass,poison", "bulbasaur", "Kanto", "img1");
        PokemonXml mockResponse = new PokemonXml(List.of(p1));

        given(pokemonService.getPokemons(1, 10)).willReturn(mockResponse);

        // When & Then
        mockMvc.perform(get("/api/pokemon/xml")
                .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/pokemons/pokemon[1]/@id").string("1"))
                .andExpect(xpath("/pokemons/pokemon[1]/@tipos").string("grass,poison"))
                .andExpect(xpath("/pokemons/pokemon[1]/nombre").string("bulbasaur"))
                .andExpect(xpath("/pokemons/pokemon[1]/region").string("Kanto"));
    }

    @Test
    void getPokemonsXml_WithPage2_ShouldReturnValidXml() throws Exception {
        // Given
        PokemonDto p11 = new PokemonDto(11, "water", "metapod", "Kanto", "img11");
        PokemonXml mockResponse = new PokemonXml(List.of(p11));

        given(pokemonService.getPokemons(2, 10)).willReturn(mockResponse);

        // When & Then
        mockMvc.perform(get("/api/pokemon/xml")
                .param("page", "2")
                .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/pokemons/pokemon[1]/@id").string("11"))
                .andExpect(xpath("/pokemons/pokemon[1]/nombre").string("metapod"));
    }
}
