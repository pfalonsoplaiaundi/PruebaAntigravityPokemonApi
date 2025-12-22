package com.example.demo.service;

import com.example.demo.dto.PokemonDto;
import com.example.demo.dto.PokemonXml;
import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class PokemonService {

    private final RestTemplate restTemplate;
    private final com.example.demo.repository.PokemonRepository pokemonRepository;
    private static final String POKEAPI_URL = "https://pokeapi.co/api/v2/pokemon/{id}";
    private Integer totalCountCache = null;
    private final java.util.Map<String, String> generationRegionCache = new java.util.concurrent.ConcurrentHashMap<>();

    public PokemonService(com.example.demo.repository.PokemonRepository pokemonRepository) {
        this.restTemplate = new RestTemplate();
        this.pokemonRepository = pokemonRepository;
    }

    private int getTotalCount() {
        if (totalCountCache != null)
            return totalCountCache;
        try {
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setAccept(List.of(org.springframework.http.MediaType.APPLICATION_JSON));
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

            JsonNode response = restTemplate.exchange(
                    "https://pokeapi.co/api/v2/pokemon-species?limit=1",
                    org.springframework.http.HttpMethod.GET,
                    entity,
                    JsonNode.class).getBody();

            if (response != null && response.has("count")) {
                totalCountCache = response.get("count").asInt();
                return totalCountCache;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1025; // Fallback to safe default
    }

    private String getRegion(String speciesUrl) {
        if (speciesUrl == null || speciesUrl.isEmpty())
            return "Unknown";

        try {
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setAccept(List.of(org.springframework.http.MediaType.APPLICATION_JSON));
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

            // 1. Fetch Species to get Generation URL
            JsonNode speciesNode = restTemplate.exchange(
                    speciesUrl,
                    org.springframework.http.HttpMethod.GET,
                    entity,
                    JsonNode.class).getBody();

            if (speciesNode == null)
                return "Unknown";

            JsonNode generationNode = speciesNode.get("generation");
            if (generationNode == null)
                return "Unknown";

            String generationUrl = generationNode.get("url").asText();

            // 2. Check Cache
            if (generationRegionCache.containsKey(generationUrl)) {
                return generationRegionCache.get(generationUrl);
            }

            // 3. Fetch Generation to get Main Region
            JsonNode genResponse = restTemplate.exchange(
                    generationUrl,
                    org.springframework.http.HttpMethod.GET,
                    entity,
                    JsonNode.class).getBody();

            if (genResponse != null && genResponse.has("main_region")) {
                String regionName = genResponse.get("main_region").get("name").asText();
                // Capitalize first letter
                if (regionName != null && !regionName.isEmpty()) {
                    regionName = regionName.substring(0, 1).toUpperCase() + regionName.substring(1);
                    generationRegionCache.put(generationUrl, regionName);
                    return regionName;
                }
            }

        } catch (Exception e) {
            System.err.println("Error fetching region: " + e.getMessage());
        }
        return "Unknown";
    }

    private String getFlavorText(String speciesUrl) {
        if (speciesUrl == null || speciesUrl.isEmpty())
            return "No description available.";

        try {
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setAccept(List.of(org.springframework.http.MediaType.APPLICATION_JSON));
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

            JsonNode speciesNode = restTemplate.exchange(
                    speciesUrl,
                    org.springframework.http.HttpMethod.GET,
                    entity,
                    JsonNode.class).getBody();

            if (speciesNode != null && speciesNode.has("flavor_text_entries")) {
                JsonNode entries = speciesNode.get("flavor_text_entries");
                for (JsonNode entry : entries) {
                    if ("en".equals(entry.get("language").get("name").asText())) {
                        return entry.get("flavor_text").asText().replace("\n", " ").replace("\f", " ");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching flavor text: " + e.getMessage());
        }
        return "No English description available.";
    }

    private org.springframework.data.jpa.domain.Specification<com.example.demo.model.Pokemon> buildSpecification(
            String name, String type, String region, Integer minH, Integer maxH, Integer minW, Integer maxW) {
        return (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
            if (name != null && !name.isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("nombre")), "%" + name.toLowerCase() + "%"));
            }
            if (type != null && !type.isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("tipos")), "%" + type.toLowerCase() + "%"));
            }
            if (region != null && !region.isEmpty()) {
                predicates.add(cb.equal(root.get("region"), region));
            }
            if (minH != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("height"), minH));
            }
            if (maxH != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("height"), maxH));
            }
            if (minW != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("weight"), minW));
            }
            if (maxW != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("weight"), maxW));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    @org.springframework.transaction.annotation.Transactional
    public PokemonXml getPokemons(int page, int size, String name, String type, String region, Integer minH,
            Integer maxH,
            Integer minW, Integer maxW) {
        // If no filters are present, we might want to keep the original PokeAPI
        // pre-fetch logic
        // but for simplicity and real-time search, database-first is better.
        org.springframework.data.jpa.domain.Specification<com.example.demo.model.Pokemon> spec = buildSpecification(
                name,
                type, region, minH, maxH, minW, maxW);
        org.springframework.data.domain.Page<com.example.demo.model.Pokemon> resultPage = pokemonRepository.findAll(
                spec,
                org.springframework.data.domain.PageRequest.of(page - 1, size));

        List<PokemonDto> resultList = resultPage.getContent().stream()
                .map(p -> new PokemonDto(p.getId(), p.getTipos(), p.getNombre(), p.getRegion(), p.getImageUrl()))
                .collect(java.util.stream.Collectors.toList());

        return new PokemonXml(resultList);
    }

    public PokemonXml getPokemons(int page, int size) {
        return getPokemons(page, size, null, null, null, null, null, null, null);
    }

    public int getMaxPages(int size, String name, String type, String region, Integer minH, Integer maxH, Integer minW,
            Integer maxW) {
        org.springframework.data.jpa.domain.Specification<com.example.demo.model.Pokemon> spec = buildSpecification(
                name,
                type, region, minH, maxH, minW, maxW);
        long count = pokemonRepository.count(spec);
        return (int) Math.ceil((double) count / size);
    }

    public int getMaxPages(int size) {
        return getMaxPages(size, null, null, null, null, null, null, null);
    }

    public java.util.Map<String, List<String>> getFilterOptions() {
        List<com.example.demo.model.Pokemon> all = pokemonRepository.findAll();
        java.util.Set<String> regions = all.stream().map(com.example.demo.model.Pokemon::getRegion)
                .collect(java.util.stream.Collectors.toSet());
        java.util.Set<String> types = all.stream().flatMap(p -> java.util.Arrays.stream(p.getTipos().split(",")))
                .map(String::trim).collect(java.util.stream.Collectors.toSet());

        java.util.Map<String, List<String>> options = new java.util.HashMap<>();
        options.put("regions", regions.stream().sorted().collect(java.util.stream.Collectors.toList()));
        options.put("types", types.stream().sorted().collect(java.util.stream.Collectors.toList()));
        return options;
    }

    @org.springframework.transaction.annotation.Transactional
    public com.example.demo.dto.PokemonDetailDto getPokemonDetail(int id) {
        java.util.Optional<com.example.demo.model.Pokemon> cached = pokemonRepository.findById(id);
        if (cached.isPresent()) {
            com.example.demo.model.Pokemon p = cached.get();
            // If the cached record doesn't have the new stats, we re-fetch to update it
            if (p.getHp() != null) {
                return new com.example.demo.dto.PokemonDetailDto(p.getId(), p.getTipos(), p.getNombre(), p.getRegion(),
                        p.getImageUrl(), p.getHeight(), p.getWeight(), p.getAbilities(), p.getHp(), p.getAttack(),
                        p.getDefense(), p.getSpecialAttack(), p.getSpecialDefense(), p.getSpeed(),
                        p.getBaseExperience(),
                        p.getFlavorText());
            }
        }

        try {
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setAccept(List.of(org.springframework.http.MediaType.APPLICATION_JSON));
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

            org.springframework.http.ResponseEntity<JsonNode> response = restTemplate.exchange(
                    POKEAPI_URL,
                    org.springframework.http.HttpMethod.GET,
                    entity,
                    JsonNode.class,
                    id);

            JsonNode root = response.getBody();

            if (root != null) {
                String name = root.get("name").asText();
                String imageUrl = "";
                JsonNode sprites = root.get("sprites");
                if (sprites != null) {
                    JsonNode other = sprites.get("other");
                    if (other != null && other.get("official-artwork") != null) {
                        imageUrl = other.get("official-artwork").get("front_default").asText();
                    } else if (sprites.get("front_default") != null) {
                        imageUrl = sprites.get("front_default").asText();
                    }
                }

                int height = root.get("height").asInt();
                int weight = root.get("weight").asInt();
                int baseExperience = root.has("base_experience") ? root.get("base_experience").asInt() : 0;

                int hp = 0, attack = 0, defense = 0, specialAttack = 0, specialDefense = 0, speed = 0;
                if (root.has("stats") && root.get("stats").isArray()) {
                    for (JsonNode statNode : root.get("stats")) {
                        String statName = statNode.get("stat").get("name").asText();
                        int baseStat = statNode.get("base_stat").asInt();
                        switch (statName) {
                            case "hp" -> hp = baseStat;
                            case "attack" -> attack = baseStat;
                            case "defense" -> defense = baseStat;
                            case "special-attack" -> specialAttack = baseStat;
                            case "special-defense" -> specialDefense = baseStat;
                            case "speed" -> speed = baseStat;
                        }
                    }
                }

                List<String> types = new java.util.ArrayList<>();
                JsonNode typesNode = root.get("types");
                if (typesNode != null && typesNode.isArray()) {
                    for (JsonNode typeEntry : typesNode) {
                        types.add(typeEntry.get("type").get("name").asText());
                    }
                }
                String tipos = String.join(",", types);

                List<String> abilities = new java.util.ArrayList<>();
                JsonNode abilitiesNode = root.get("abilities");
                if (abilitiesNode != null && abilitiesNode.isArray()) {
                    for (JsonNode abilityEntry : abilitiesNode) {
                        abilities.add(abilityEntry.get("ability").get("name").asText());
                    }
                }
                String abilitiesStr = String.join(",", abilities);

                String region = "Unknown";
                String flavorText = "No description available.";
                if (root.has("species") && root.get("species").has("url")) {
                    String speciesUrl = root.get("species").get("url").asText();
                    region = getRegion(speciesUrl);
                    flavorText = getFlavorText(speciesUrl);
                }

                com.example.demo.model.Pokemon p = new com.example.demo.model.Pokemon(id, name, tipos, region, imageUrl,
                        height, weight, abilitiesStr, hp, attack, defense, specialAttack, specialDefense, speed,
                        baseExperience, flavorText);
                pokemonRepository.save(p);

                return new com.example.demo.dto.PokemonDetailDto(id, tipos, name, region, imageUrl, height, weight,
                        abilitiesStr, hp, attack, defense, specialAttack, specialDefense, speed, baseExperience,
                        flavorText);
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch pokemon detail " + id + ": " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
