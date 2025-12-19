package com.example.demo.dto;

import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import java.util.List;

@JsonRootName(value = "pokemons")
public class PokemonXml {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "pokemon")
    private List<PokemonDto> pokemons;

    public PokemonXml() {
    }

    public PokemonXml(List<PokemonDto> pokemons) {
        this.pokemons = pokemons;
    }

    public List<PokemonDto> getPokemons() {
        return pokemons;
    }

    public void setPokemons(List<PokemonDto> pokemons) {
        this.pokemons = pokemons;
    }
}
