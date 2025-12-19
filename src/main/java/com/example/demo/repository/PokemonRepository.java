package com.example.demo.repository;

import com.example.demo.model.Pokemon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PokemonRepository extends JpaRepository<Pokemon, Integer>,
        org.springframework.data.jpa.repository.JpaSpecificationExecutor<Pokemon> {
    List<Pokemon> findByIdBetween(Integer startId, Integer endId);
}
