package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonRootName;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

@JsonRootName(value = "pokemon_detail")
public class PokemonDetailDto extends PokemonDto {

    private String imageUrl;
    private int height;
    private int weight;

    @JacksonXmlProperty(localName = "abilities")
    private String abilities;

    public PokemonDetailDto() {
    }

    public PokemonDetailDto(Integer id, String tipos, String nombre, String region, String imageUrl, int height,
            int weight, String abilities) {
        super(id, tipos, nombre, region, imageUrl);
        this.imageUrl = imageUrl;
        this.height = height;
        this.weight = weight;
        this.abilities = abilities;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public String getAbilities() {
        return abilities;
    }

    public void setAbilities(String abilities) {
        this.abilities = abilities;
    }
}
